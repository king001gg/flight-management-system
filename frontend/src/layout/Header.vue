<template>
  <el-header class="app-header">
    <div class="header-left">
      <!-- 折叠按钮 -->
      <el-button
        :icon="collapsed ? Expand : Fold"
        text
        size="large"
        class="collapse-trigger"
        @click="$emit('toggle')"
      />

      <!-- 面包屑 -->
      <el-breadcrumb separator="/">
        <el-breadcrumb-item :to="{ path: '/' }">
          <el-icon><HomeFilled /></el-icon>
        </el-breadcrumb-item>
        <el-breadcrumb-item>
          {{ route.meta.title || route.name }}
        </el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <!-- 连接状态 -->
      <el-tag
        :type="backendOnline ? 'success' : 'danger'"
        size="small"
        effect="dark"
        class="status-tag"
      >
        {{ backendOnline ? '● 后端已连接' : '● 后端离线' }}
      </el-tag>

      <!-- 用户区 -->
      <el-dropdown trigger="click">
        <span class="user-area">
          <el-avatar :size="32" icon="UserFilled" />
          <span class="username">管理员</span>
          <el-icon><ArrowDown /></el-icon>
        </span>
      </el-dropdown>
    </div>
  </el-header>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'

defineProps({
  collapsed: { type: Boolean, default: false }
})
defineEmits(['toggle'])

const route = useRoute()
const backendOnline = ref(false)

onMounted(async () => {
  try {
    const res = await fetch('/api/flights')
    backendOnline.value = res.ok
  } catch {
    backendOnline.value = false
  }
})
</script>

<style scoped>
.app-header {
  height: 56px !important;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-trigger {
  font-size: 20px;
  color: #606266;
  padding: 4px;
}

.status-tag {
  font-size: 12px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-area {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 8px;
  transition: background 0.2s;
}

.user-area:hover {
  background: #f5f7fa;
}

.username {
  font-size: 14px;
  color: #303133;
}
</style>
