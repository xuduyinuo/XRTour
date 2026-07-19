<template>
  <section class="ai-chat-page">
    <div class="ai-workbench">
      <aside class="ai-workbench-left">
        <div class="ai-chat-badge">XRTour AI</div>
        <h1>共同体意识文旅知识工作台</h1>
        <p>围绕交流交往交融、民族团结故事、满族非遗、研学路线和游览建议进行问答。</p>
        <el-button type="primary" @click="newChat">新建对话</el-button>
        <div class="ai-topic-group">
          <span>主题入口</span>
          <button v-for="item in suggestions" :key="item" type="button" @click="useSuggestion(item)">{{ item }}</button>
        </div>
      </aside>

      <main class="ai-chat-main">
        <div class="chat-workbench-head">
          <div>
            <h2>AI 问答</h2>
            <p>回答将优先基于本地知识库，并在右侧展示参考来源与相关知识关系。</p>
          </div>
          <div class="chat-actions">
            <el-button :disabled="messages.length <= 1" @click="exportCurrentChat">导出对话</el-button>
          </div>
        </div>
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

        <div class="chat-input">
          <el-input v-model="question" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="例如：民族团结故事如何体现中华民族共同体意识？" @keyup.ctrl.enter="ask" />
          <el-button type="primary" :loading="loading" @click="ask">发送</el-button>
        </div>
      </main>

      <aside class="ai-insight-panel">
        <section>
          <h2>参考来源</h2>
          <div v-if="sources.length" class="source-stack">
            <router-link v-for="item in sources" :key="item.id" :to="`/knowledge/${item.id}`" class="source-card">
              <strong>{{ item.title }}</strong>
              <span>{{ item.summary }}</span>
            </router-link>
          </div>
          <el-empty v-else description="回答后展示引用来源" />
        </section>

        <section>
          <h2>相关知识关系</h2>
          <div v-if="relatedRelations.length" class="relation-stack">
            <article v-for="item in relatedRelations" :key="item.id">
              <el-tag size="small">{{ item.relationLabel || item.relationType }}</el-tag>
              <p>{{ item.description || '暂无关系说明' }}</p>
            </article>
          </div>
          <el-empty v-else description="暂无相关关系" />
        </section>

        <section>
          <h2>继续追问</h2>
          <button v-for="item in followUps" :key="item" class="follow-up-button" type="button" @click="useSuggestion(item)">{{ item }}</button>
        </section>
      </aside>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, nextTick, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { publicAiChatHistory, publicKnowledgeGraph } from '@/api/public'
import type { AiChatLog, KnowledgeRelation, KnowledgeSource } from '@/types'
import { parseSseChunk } from '@/utils/sse'

interface ChatMessage {
  id: number
  role: 'user' | 'assistant'
  content: string
  streaming?: boolean
}

const suggestions = [
  '民族团结故事如何体现中华民族共同体意识？',
  '请推荐一条共同体主题研学路线',
  '满族非遗体验如何讲好交流交往交融？',
  '仙人洞镇有哪些适合研学讲解的知识点？'
]
const followUps = [
  '把回答整理成三分钟讲解词',
  '推荐可搭配参观的资源',
  '提炼适合学生研学的问题'
]
const initialMessage: ChatMessage = { id: 1, role: 'assistant', content: '你好，我可以基于仙人洞镇本地知识库回答文旅资源、民族团结故事、满族非遗体验和铸牢中华民族共同体意识相关问题。' }
const SESSION_KEY = 'xrtour_ai_chat_session_id'
const MESSAGE_KEY_PREFIX = 'xrtour_ai_chat_messages_'
const route = useRoute()
const question = ref('')
const loading = ref(false)
const sources = ref<KnowledgeSource[]>([])
const relatedRelations = ref<KnowledgeRelation[]>([])
const chatWindow = ref<HTMLDivElement>()
const sessionId = ref(loadSessionId())
const messages = ref<ChatMessage[]>(loadLocalMessages())
const currentAssistantText = computed(() => {
  const item = [...messages.value].reverse().find(message => message.role === 'assistant')
  return item?.content || ''
})

onMounted(async () => {
  if (typeof route.query.q === 'string') {
    question.value = route.query.q
  } else if (route.query.topic === 'community') {
    question.value = suggestions[0]
  }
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
  relatedRelations.value = []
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
      loadRelatedRelations()
    } catch {
      sources.value = []
      relatedRelations.value = []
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

async function loadRelatedRelations() {
  const sourceIds = sources.value.slice(0, 3).map(item => item.id)
  if (!sourceIds.length) {
    relatedRelations.value = []
    return
  }
  try {
    const relationGroups = await Promise.all(sourceIds.map(id => publicKnowledgeGraph(id).catch(() => [])))
    const map = new Map<number, KnowledgeRelation>()
    relationGroups.flat().forEach(item => map.set(item.id, item))
    relatedRelations.value = [...map.values()].slice(0, 6)
  } catch {
    relatedRelations.value = []
  }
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
  relatedRelations.value = []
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
