<template>
  <section class="ai-chat-page">
    <div class="ai-chat-shell">
      <aside class="ai-chat-aside">
        <div class="ai-chat-badge">XRTour AI</div>
        <h1>仙人洞镇文旅知识助手</h1>
        <p>围绕景点介绍、满族文化、非遗体验、民族团结故事和游览建议进行问答。</p>
        <div class="ai-chat-hints">
          <button v-for="item in suggestions" :key="item" type="button" @click="useSuggestion(item)">{{ item }}</button>
        </div>
      </aside>

      <div class="ai-chat-main">
        <div ref="chatWindow" class="chat-window">
          <div v-for="item in messages" :key="item.id" class="chat-row" :class="item.role">
            <div class="chat-avatar">{{ item.role === 'user' ? '我' : 'AI' }}</div>
            <div class="chat-message" :class="item.role">
              <p>{{ item.content }}</p>
              <div v-if="item.streaming" class="stream-cursor"></div>
            </div>
          </div>
          <div v-if="loading && !currentAssistantText" class="chat-row assistant">
            <div class="chat-avatar">AI</div>
            <div class="chat-message assistant typing">
              <span></span><span></span><span></span>
            </div>
          </div>
        </div>

        <div v-if="sources.length" class="source-list">
          <h3>参考来源</h3>
          <router-link v-for="item in sources" :key="item.id" :to="`/knowledge/${item.id}`" class="source-card">
            <strong>{{ item.title }}</strong>
            <span>{{ item.summary }}</span>
          </router-link>
        </div>

        <div class="chat-actions">
          <el-button @click="newChat">新建对话</el-button>
          <el-button :disabled="messages.length <= 1" @click="exportCurrentChat">导出当前对话</el-button>
        </div>

        <div class="chat-input">
          <el-input v-model="question" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="例如：仙人洞镇有哪些适合体验满族文化的内容？" @keyup.ctrl.enter="ask" />
          <el-button type="primary" :loading="loading" @click="ask">发送</el-button>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { publicAiChatHistory } from '@/api/public'
import type { AiChatLog, KnowledgeSource } from '@/types'
import { parseSseChunk } from '@/utils/sse'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  streaming?: boolean
}

const suggestions = [
  '仙人洞镇有哪些适合体验满族文化的内容？',
  '请推荐一条非遗体验路线',
  '民族团结故事适合怎么讲解？'
]
const initialMessage: ChatMessage = { id: 1, role: 'assistant', content: '你好，我可以基于仙人洞镇本地知识库回答景点、满族文化、非遗体验和游览建议。' }
const SESSION_KEY = 'xrtour_ai_chat_session_id'
const MESSAGE_KEY_PREFIX = 'xrtour_ai_chat_messages_'
const question = ref('')
const loading = ref(false)
const sources = ref<KnowledgeSource[]>([])
const chatWindow = ref<HTMLDivElement>()
const sessionId = ref(loadSessionId())
const messages = ref<ChatMessage[]>(loadLocalMessages())
const currentAssistantText = computed(() => {
  const item = [...messages.value].reverse().find(message => message.role === 'assistant')
  return item?.content || ''
})

onMounted(async () => {
  await loadRemoteHistory()
  scrollToBottom()
})

watch(messages, persistMessages, { deep: true })

async function ask() {
  const value = question.value.trim()
  if (!value) {
    ElMessage.warning('请输入问题')
    return
  }
  const userMessage = { id: Date.now(), role: 'user' as const, content: value }
  const assistantMessage: ChatMessage = { id: Date.now() + 1, role: 'assistant', content: '', streaming: true }
  messages.value.push(userMessage, assistantMessage)
  const assistantIndex = messages.value.length - 1
  question.value = ''
  sources.value = []
  loading.value = true
  await scrollToBottom()
  try {
    const response = await fetch('/api/public/ai/chat/stream', {
      method: 'POST',
      headers: chatHeaders(),
      body: JSON.stringify({ question: value, sessionId: sessionId.value })
    })
    if (!response.body) throw new Error('浏览器不支持流式响应')
    const reader = response.body.getReader()
    const decoder = new TextDecoder()
    let buffer = ''
    while (true) {
      const { done, value: chunk } = await reader.read()
      if (done) break
      const parsed = parseSseChunk(buffer, decoder.decode(chunk, { stream: true }))
      buffer = parsed.buffer
      parsed.events.forEach(event => handleSse(event.event, event.data, assistantIndex))
    }
  } catch (error) {
    updateAssistant(assistantIndex, `\n请求失败：${(error as Error).message}`)
  } finally {
    messages.value[assistantIndex] = { ...messages.value[assistantIndex], streaming: false }
    loading.value = false
    scrollToBottom()
  }
}

function handleSse(event: string, data: string, assistantIndex: number) {
  if (event === 'answer_delta') {
    updateAssistant(assistantIndex, data)
  } else if (event === 'session') {
    sessionId.value = data
    localStorage.setItem(SESSION_KEY, data)
  } else if (event === 'sources') {
    try {
      sources.value = JSON.parse(data)
    } catch {
      sources.value = []
    }
  } else if (event === 'error') {
    updateAssistant(assistantIndex, data)
  }
}

function updateAssistant(index: number, delta: string) {
  const current = messages.value[index]
  messages.value[index] = { ...current, content: current.content + delta }
  scrollToBottom()
}

function useSuggestion(value: string) {
  question.value = value
}

async function loadRemoteHistory() {
  try {
    const logs = await publicAiChatHistory(sessionId.value)
    if (!logs.length) {
      return
    }
    messages.value = [initialMessage, ...logs.flatMap(logToMessages)]
  } catch {
    // 本地缓存仍可恢复对话，历史接口失败时不打断使用。
  }
}

function logToMessages(log: AiChatLog): ChatMessage[] {
  const base = Number(log.id || Date.now())
  return [
    { id: base * 2, role: 'user', content: log.question },
    { id: base * 2 + 1, role: 'assistant', content: log.answer || '' }
  ]
}

function newChat() {
  sessionId.value = crypto.randomUUID()
  localStorage.setItem(SESSION_KEY, sessionId.value)
  messages.value = [{ ...initialMessage, id: Date.now() }]
  sources.value = []
}

function exportCurrentChat() {
  const content = messages.value
    .filter(item => item.content.trim())
    .map(item => `${item.role === 'user' ? '我' : 'AI'}：${item.content}`)
    .join('\n\n')
  downloadText(`xrtour-ai-chat-${new Date().toISOString().slice(0, 10)}.txt`, content)
}

function downloadText(filename: string, content: string) {
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  link.click()
  URL.revokeObjectURL(url)
}

function loadSessionId() {
  const saved = localStorage.getItem(SESSION_KEY)
  if (saved) return saved
  const value = crypto.randomUUID()
  localStorage.setItem(SESSION_KEY, value)
  return value
}

function loadLocalMessages() {
  try {
    const value = localStorage.getItem(`${MESSAGE_KEY_PREFIX}${sessionId.value}`)
    if (value) {
      const parsed = JSON.parse(value) as ChatMessage[]
      if (parsed.length) return parsed
    }
  } catch {
    // ignore malformed local cache
  }
  return [{ ...initialMessage }]
}

function persistMessages() {
  const stableMessages = messages.value.map(item => ({ ...item, streaming: false }))
  localStorage.setItem(`${MESSAGE_KEY_PREFIX}${sessionId.value}`, JSON.stringify(stableMessages))
}

function chatHeaders() {
  const headers: Record<string, string> = { 'Content-Type': 'application/json' }
  const token = localStorage.getItem('xrtour_token')
  if (token) {
    headers.Authorization = `Bearer ${token}`
  }
  return headers
}

async function scrollToBottom() {
  await nextTick()
  if (chatWindow.value) {
    chatWindow.value.scrollTop = chatWindow.value.scrollHeight
  }
}
</script>
