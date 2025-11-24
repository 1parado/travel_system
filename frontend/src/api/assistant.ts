import http from './http'

export function chat(payload: { message: string }) {
  return http.post('/assistant/chat', payload)
}