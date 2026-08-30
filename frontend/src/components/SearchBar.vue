<template>
  <div class="search-bar">
    <el-input
      v-model="keyword"
      placeholder="输入航班编号、城市、航空公司等进行模糊搜索"
      clearable
      class="search-input"
      @keyup.enter="handleSearch"
      @clear="handleClear"
    >
      <template #prefix>
        <el-icon><Search /></el-icon>
      </template>
    </el-input>
    <el-button type="primary" @click="handleSearch" :icon="Search">
      搜索
    </el-button>
    <el-button @click="handleClear">
      显示全部
    </el-button>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search } from '@element-plus/icons-vue'

const emit = defineEmits(['search', 'refresh'])
const keyword = ref('')

function handleSearch() {
  if (keyword.value.trim()) {
    emit('search', keyword.value.trim())
  } else {
    emit('refresh')
  }
}

function handleClear() {
  keyword.value = ''
  emit('refresh')
}

defineExpose({ keyword })
</script>

<style scoped>
.search-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 0;
}

.search-input {
  flex: 1;
  max-width: 480px;
}
</style>
