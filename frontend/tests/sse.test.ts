import assert from 'node:assert/strict'
import { parseSseChunk } from '../src/utils/sse.ts'

let state = parseSseChunk('', 'event:answer_delta\ndata:资料\n\n')
assert.equal(state.events.length, 1)
assert.deepEqual(state.events[0], { event: 'answer_delta', data: '资料' })
assert.equal(state.buffer, '')

state = parseSseChunk('', 'event:answer_delta\ndata:第一行\ndata:第二行\n\n')
assert.deepEqual(state.events[0], { event: 'answer_delta', data: '第一行\n第二行' })

state = parseSseChunk('', 'event:sources\ndata:[{"id":1')
assert.equal(state.events.length, 0)
state = parseSseChunk(state.buffer, ',"title":"知识"}]\n\n')
assert.equal(state.events[0].event, 'sources')
assert.equal(state.events[0].data, '[{"id":1,"title":"知识"}]')

console.log('sse tests passed')
