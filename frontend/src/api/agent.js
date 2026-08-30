import { apiClient } from './client'

export const agentApi = {
  async chat(message) {
    const res = await apiClient.post('/agent/chat', { message })
    return res.data?.reply || '抱歉，未获取到回复。'
  },
  async getTools() {
    const res = await apiClient.get('/agent/tools')
    return res.data || {}
  }
}
