import { ref } from 'vue'
import { agentApi } from '../api/agent'

/**
 * AI Agent 组合式函数
 *
 * 封装 Agent 聊天逻辑：发送消息、流式回复、状态管理
 */
export function useAgent() {
  const messages = ref([])
  const isLoading = ref(false)
  const isOnline = ref(false)
  const error = ref(null)

  /** 检查 Agent 是否在线 */
  async function checkOnline() {
    try {
      await agentApi.getTools()
      isOnline.value = true
    } catch {
      isOnline.value = false
    }
  }

  /** 发送消息 */
  async function send(text) {
    if (!text?.trim() || isLoading.value) return

    messages.value.push({ role: 'user', content: text })

    const aiMsg = { role: 'assistant', content: '', isTyping: true }
    messages.value.push(aiMsg)
    isLoading.value = true
    error.value = null

    try {
      const reply = await agentApi.chat(text)

      // 模拟打字效果
      aiMsg.isTyping = false
      const chars = [...reply]
      for (let i = 0; i < chars.length; i += 2) {
        aiMsg.content = chars.slice(0, i + 2).join('')
        await new Promise(r => setTimeout(r, 12))
      }
      aiMsg.content = reply
    } catch (e) {
      aiMsg.isTyping = false
      aiMsg.content = `❌ ${e.message}`
      error.value = e.message
      isOnline.value = false
    } finally {
      isLoading.value = false
    }
  }

  /** 清空对话 */
  function clear() {
    messages.value = []
    error.value = null
  }

  return { messages, isLoading, isOnline, error, checkOnline, send, clear }
}
