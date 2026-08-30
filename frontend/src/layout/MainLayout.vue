<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <Sidebar :collapsed="sidebarCollapsed" @toggle="toggleSidebar" />

    <!-- 右侧主体 -->
    <el-container class="right-container">
      <!-- 顶栏 -->
      <Header :collapsed="sidebarCollapsed" @toggle="toggleSidebar" />

      <!-- 内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade-slide" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>

      <!-- 底栏 -->
      <el-footer class="app-footer">
        <span>✈️ 航空公司航班查询系统 — Full Stack Edition</span>
        <span class="footer-version">v2.0</span>
      </el-footer>
    </el-container>

    <!-- AI 航班助手 -->
    <AIChat />
  </el-container>
</template>

<script setup>
import { ref } from 'vue'
import Sidebar from './Sidebar.vue'
import Header from './Header.vue'
import AIChat from '../components/AIChat.vue'

const sidebarCollapsed = ref(false)
function toggleSidebar() {
  sidebarCollapsed.value = !sidebarCollapsed.value
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
  overflow: hidden;
}

.right-container {
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f0f2f5;
}

.app-footer {
  height: 40px !important;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 13px;
  color: #909399;
  background: #fff;
  border-top: 1px solid #e4e7ed;
}

.footer-version {
  background: #ecf5ff;
  color: #409eff;
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
  font-weight: 600;
}

/* 页面切换动画 */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.25s ease;
}
.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}
.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>
