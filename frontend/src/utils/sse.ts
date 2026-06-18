export interface SseEvent {
  event: string
  data: string
}

export function parseSseChunk(previousBuffer: string, chunk: string): { events: SseEvent[]; buffer: string } {
  const text = previousBuffer + chunk
  const parts = text.split(/\r?\n\r?\n/)
  const buffer = parts.pop() || ''
  const events = parts
    .map(parseEventBlock)
    .filter((event): event is SseEvent => event !== null)

  return { events, buffer }
}

function parseEventBlock(block: string): SseEvent | null {
  let event = 'message'
  const data: string[] = []

  block.split(/\r?\n/).forEach((line) => {
    if (line.startsWith('event:')) {
      event = line.slice(6).trim()
    } else if (line.startsWith('data:')) {
      data.push(line.slice(5).replace(/^ /, ''))
    }
  })

  if (!data.length) {
    return null
  }

  return {
    event,
    data: data.join('\n')
  }
}
