<template>
  <div class="ai-chat-trigger" v-if="!isOpen" @click="toggleChat" title="AI 航班助手">
    <el-button type="primary" circle size="large" class="trigger-btn">
      <el-icon :size="24"><ChatDotRound /></el-icon>
    </el-button>
  </div>

  <transition name="slide-panel">
    <div v-if="isOpen" class="ai-chat-panel">
      <div class="panel-header">
        <div class="header-left">
          <el-icon :size="20" color="#409eff"><Cpu /></el-icon>
          <div>
            <span class="header-title">AI 航班助手</span>
            <span class="header-subtitle">{{ agent.isOnline.value ? '在线 · 已就绪' : '离线' }}</span>
          </div>
        </div>
        <div class="header-right">
          <el-button text circle @click="agent.clear()"><el-icon><Delete /></el-icon></el-button>
          <el-button text circle @click="toggleChat"><el-icon><Close /></el-icon></el-button>
        </div>
      </div>

      <div class="panel-messages" ref="msgContainer">
        <div v-if="!agent.messages.value.length" class="empty-state">
          <el-icon :size="48" color="#dcdfe6"><ChatLineSquare /></el-icon>
          <h3>有什么可以帮您的？</h3>
          <div class="suggestion-chips">
            <div v-for="s in AI_SUGGESTIONS" :key="s" class="suggestion-chip" @click="agent.send(s)">{{ s }}</div>
          </div>
        </div>
        <AIChatMessage v-for="(msg, i) in agent.messages.value" :key="i"
          :role="msg.role" :content="msg.content" :is-typing="msg.isTyping" @copy="copyText" />
        <div ref="scrollAnchor"></div>
      </div>

      <div class="panel-input">
        <el-input v-model="input" placeholder="输入问题..." :disabled="agent.isLoading.value"
          @keyup.enter.exact="send()" type="textarea" :autosize="{ minRows:1, maxRows:4 }" resize="none" class="chat-input">
          <template #suffix>
            <el-button type="primary" circle size="small" :disabled="!input.trim() || agent.isLoading.value"
              @click="send()" :loading="agent.isLoading.value">
              <el-icon v-if="!agent.isLoading.value"><Promotion /></el-icon>
            </el-button>
          </template>
        </el-input>
        <span class="input-hint">Enter 发送 · Shift+Enter 换行 · Ctrl+K 开关</span>
      </div>
    </div>
  </transition>
</template>

<script setup>
import { ref, nextTick, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useAgent } from '../composables/useAgent'
import { AI_SUGGESTIONS } from '../config'
import AIChatMessage from './AIChatMessage.vue'

const agent = useAgent()
const isOpen = ref(false)
const input = ref('')
const msgContainer = ref(null)
const scrollAnchor = ref(null)

function toggleChat() { isOpen.value = !isOpen.value; if (isOpen.value) { agent.checkOnline(); nextTick(scrollBottom) } }
function send() { const t = input.value.trim(); if (t) { agent.send(t); input.value = ''; nextTick(() => setTimeout(scrollBottom, 100)) } }
function scrollBottom() { scrollAnchor.value?.scrollIntoView({ behavior: 'smooth' }) }
async function copyText(t) { try { await navigator.clipboard.writeText(t); ElMessage.success('已复制') } catch { /* ignore */ } }

function handleExternalOpen(e) { if (!isOpen.value) toggleChat(); if (e.detail?.query) nextTick(() => agent.send(e.detail.query)) }
function handleKeydown(e) { if (e.ctrlKey && e.key === 'k') { e.preventDefault(); toggleChat() } }

onMounted(() => { window.addEventListener('keydown', handleKeydown); window.addEventListener('ai-chat-open', handleExternalOpen) })
onUnmounted(() => { window.removeEventListener('keydown', handleKeydown); window.removeEventListener('ai-chat-open', handleExternalOpen) })
</script>

<style scoped>
.ai-chat-trigger { position: fixed; bottom: 24px; right: 24px; z-index: 999 }
.trigger-btn { width: 52px; height: 52px; box-shadow: 0 4px 16px rgba(64,158,255,.4); animation: pulse 2s infinite }
@keyframes pulse { 0%,100%{ box-shadow: 0 4px 16px rgba(64,158,255,.4) } 50%{ box-shadow: 0 4px 24px rgba(64,158,255,.7) } }
.ai-chat-panel { position: fixed; top:0; right:0; width:420px; height:100vh; background:#fff; box-shadow: -4px 0 24px rgba(0,0,0,.12); z-index:1000; display:flex; flex-direction:column }
.panel-header { display:flex; justify-content:space-between; align-items:center; padding:14px 16px; border-bottom:1px solid #ebeef5; background:#fafafa }
.header-left { display:flex; align-items:center; gap:10px }
.header-title { font-size:15px; font-weight:700; color:#303133; display:block }
.header-subtitle { font-size:11px; color:#67c23a }
.header-right { display:flex; gap:4px }
.panel-messages { flex:1; overflow-y:auto; padding:16px }
.panel-messages::-webkit-scrollbar { width:4px }
.panel-messages::-webkit-scrollbar-thumb { background:#dcdfe6; border-radius:2px }
.empty-state { display:flex; flex-direction:column; align-items:center; justify-content:center; height:100%; text-align:center; gap:8px; padding:40px 20px }
.empty-state h3 { font-size:18px; color:#303133; margin-top:12px }
.suggestion-chips { display:flex; flex-wrap:wrap; gap:8px; margin-top:20px; justify-content:center }
.suggestion-chip { padding:8px 14px; background:#ecf5ff; color:#409eff; border-radius:18px; font-size:13px; cursor:pointer; transition:all .2s; border:1px solid #d9ecff }
.suggestion-chip:hover { background:#409eff; color:#fff; transform:translateY(-1px) }
.panel-input { padding:12px 16px; border-top:1px solid #ebeef5; background:#fafafa }
.chat-input :deep(.el-textarea__inner) { border-radius:12px; padding-right:48px; font-size:14px; line-height:1.5 }
.send-btn { position:absolute; right:8px; bottom:8px }
.input-hint { display:block; text-align:center; font-size:11px; color:#c0c4cc; margin-top:6px }
.slide-panel-enter-active { transition:all .35s cubic-bezier(.4,0,.2,1) }
.slide-panel-leave-active { transition:all .25s cubic-bezier(.4,0,.2,1) }
.slide-panel-enter-from,.slide-panel-leave-to { transform:translateX(100%); opacity:0 }
@media (max-width:480px) { .ai-chat-panel { width:100vw } }
</style>
