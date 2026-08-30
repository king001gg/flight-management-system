<template>
  <div class="chat-message" :class="role">
    <!-- AI 头像 -->
    <div class="message-avatar">
      <el-avatar :size="32" v-if="role === 'assistant'">
        <el-icon :size="18"><Cpu /></el-icon>
      </el-avatar>
      <el-avatar :size="32" v-else icon="UserFilled" />
    </div>

    <!-- 消息内容 -->
    <div class="message-body">
      <!-- 工具调用提示 -->
      <div v-if="toolCalls?.length" class="tool-call-badge">
        <el-icon><Setting /></el-icon>
        <span>正在调用工具: {{ toolCalls.join(', ') }}</span>
      </div>

      <!-- 文本内容（支持简单 Markdown） -->
      <div class="message-text" v-html="renderedContent" />

      <!-- 打字中指示器 -->
      <span v-if="isTyping" class="typing-indicator">
        <span class="dot"></span><span class="dot"></span><span class="dot"></span>
      </span>

      <!-- 操作按钮（仅 AI 回复） -->
      <div v-if="role === 'assistant' && !isTyping && content" class="message-actions">
        <el-button text size="small" @click="$emit('copy', content)">
          <el-icon><CopyDocument /></el-icon> 复制
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  role: { type: String, default: 'user' },    // 'user' | 'assistant' | 'system'
  content: { type: String, default: '' },
  toolCalls: { type: Array, default: null },
  isTyping: { type: Boolean, default: false }
})

defineEmits(['copy'])

/** 简单 Markdown 渲染 (加粗、代码、换行) */
const renderedContent = computed(() => {
  if (!props.content) return ''
  let text = props.content
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
    .replace(/`(.+?)`/g, '<code>$1</code>')
    .replace(/\n/g, '<br>')
    .replace(/✅/g, '<span style="color:#67c23a">✅</span>')
    .replace(/❌/g, '<span style="color:#f56c6c">❌</span>')
    .replace(/📊/g, '<span style="font-size:1.2em">📊</span>')
    .replace(/✈️/g, '<span style="font-size:1.2em">✈️</span>')
  return text
})
</script>

<style scoped>
.chat-message {
  display: flex;
  gap: 10px;
  padding: 8px 0;
  animation: fadeIn 0.3s ease;
}

.chat-message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-body {
  max-width: 82%;
}

.chat-message.user .message-body {
  text-align: right;
}

.message-text {
  display: inline-block;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
}

.chat-message.user .message-text {
  background: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.chat-message.assistant .message-text {
  background: #f4f4f5;
  color: #303133;
  border-bottom-left-radius: 4px;
}

.message-text :deep(strong) {
  color: #303133;
  font-weight: 700;
}

.message-text :deep(code) {
  background: rgba(0,0,0,0.06);
  padding: 1px 5px;
  border-radius: 3px;
  font-size: 13px;
}

.tool-call-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  padding: 4px 10px;
  background: #fdf6ec;
  border: 1px solid #faecd8;
  border-radius: 6px;
  margin-bottom: 6px;
}

.typing-indicator {
  display: inline-flex;
  gap: 4px;
  padding: 10px 16px;
  background: #f4f4f5;
  border-radius: 12px;
}

.dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #909399;
  animation: bounce 1.4s infinite ease-in-out;
}

.dot:nth-child(1) { animation-delay: 0s; }
.dot:nth-child(2) { animation-delay: 0.2s; }
.dot:nth-child(3) { animation-delay: 0.4s; }

.message-actions {
  margin-top: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.chat-message:hover .message-actions {
  opacity: 1;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(8px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0.8); opacity: 0.4; }
  40% { transform: scale(1); opacity: 1; }
}
</style>
