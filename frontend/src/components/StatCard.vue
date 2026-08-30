<template>
  <el-card shadow="hover" class="stat-card" :body-style="{ padding: '20px' }">
    <div class="stat-card-inner">
      <!-- 左侧：图标和信息 -->
      <div class="stat-info">
        <span class="stat-label">{{ label }}</span>
        <div class="stat-value">
          <span class="stat-number">{{ formattedValue }}</span>
          <span v-if="unit" class="stat-unit">{{ unit }}</span>
        </div>
        <span v-if="trend !== undefined" class="stat-trend" :class="trend >= 0 ? 'up' : 'down'">
          <el-icon :size="14">
            <Top v-if="trend >= 0" />
            <Bottom v-else />
          </el-icon>
          {{ Math.abs(trend) }}% vs 上月
        </span>
      </div>

      <!-- 右侧：图标背景 -->
      <div class="stat-icon-wrap" :style="{ background: iconBg }">
        <el-icon :size="28" :color="iconColor">
          <component :is="icon" />
        </el-icon>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  label: { type: String, required: true },
  value: { type: [Number, String], default: 0 },
  unit: { type: String, default: '' },
  icon: { type: String, default: 'DataAnalysis' },
  iconColor: { type: String, default: '#409eff' },
  iconBg: { type: String, default: '#ecf5ff' },
  trend: { type: Number, default: undefined },
  precision: { type: Number, default: 2 }
})

const formattedValue = computed(() => {
  const v = Number(props.value)
  if (isNaN(v)) return props.value
  return v.toLocaleString('zh-CN', {
    minimumFractionDigits: 0,
    maximumFractionDigits: props.precision
  })
})
</script>

<style scoped>
.stat-card {
  border-radius: 12px;
  transition: transform 0.2s, box-shadow 0.2s;
}

.stat-card:hover {
  transform: translateY(-2px);
}

.stat-card-inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.stat-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.stat-number {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-unit {
  font-size: 14px;
  color: #909399;
}

.stat-trend {
  font-size: 12px;
  display: flex;
  align-items: center;
  gap: 2px;
}

.stat-trend.up { color: #67c23a; }
.stat-trend.down { color: #f56c6c; }

.stat-icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}
</style>
