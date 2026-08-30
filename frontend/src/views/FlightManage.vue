<template>
  <div class="flight-manage">
    <!-- 页面标题 -->
    <div class="page-title">
      <h2>🛫 航班管理</h2>
      <span class="title-desc">管理所有航班信息 — 查询、添加、修改、删除</span>
    </div>

    <!-- 工具栏 -->
    <div class="toolbar">
      <div class="toolbar-left">
        <SearchBar ref="searchBarRef" @search="handleSearch" @refresh="loadFlights" />
      </div>
      <div class="toolbar-right">
        <el-button type="primary" size="large" @click="openAddDialog" :icon="Plus">
          添加航班
        </el-button>
        <el-button
          type="warning"
          size="large"
          @click="openEditDialog"
          :disabled="!selectedFlight"
          :icon="Edit"
        >
          修改航班
        </el-button>
        <el-button
          type="danger"
          size="large"
          @click="handleDelete"
          :disabled="!selectedFlight"
          :icon="Delete"
        >
          删除航班
        </el-button>
      </div>
    </div>

    <!-- 表格卡片 -->
    <el-card shadow="never" class="table-card">
      <!-- 表格统计条 -->
      <div class="table-stats" v-if="!loading">
        <span>
          共 <strong>{{ flights.length }}</strong> 条航班记录
        </span>
        <span v-if="selectedFlight">
          已选中: <el-tag size="small" type="primary">{{ selectedFlight.flightNumber }}</el-tag>
          (ID: {{ selectedFlight.id }})
        </span>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-wrap">
        <el-skeleton :rows="6" animated />
      </div>

      <!-- 空状态 -->
      <el-empty
        v-else-if="!flights.length"
        description="暂无航班数据，点击「添加航班」开始添加"
        :image-size="120"
      >
        <el-button type="primary" @click="openAddDialog">添加航班</el-button>
      </el-empty>

      <!-- 表格 -->
      <el-table
        v-else
        ref="tableRef"
        :data="flights"
        stripe
        highlight-current-row
        @row-click="handleSelect"
        @current-change="handleCurrentChange"
        style="width: 100%"
        :header-cell-style="headerStyle"
        :max-height="500"
        row-key="id"
      >
        <el-table-column type="index" label="#" width="50" align="center" />
        <el-table-column prop="id" label="ID" width="60" align="center" sortable />
        <el-table-column prop="flightNumber" label="航班编号" width="115" sortable>
          <template #default="{ row }">
            <el-tag effect="dark" type="primary" size="small">{{ row.flightNumber }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="departureTime" label="起飞时间" width="160" sortable />
        <el-table-column prop="duration" label="飞行时长" width="100" align="center" sortable>
          <template #default="{ row }">
            <span class="duration-cell">{{ row.duration }} 分钟</span>
          </template>
        </el-table-column>
        <el-table-column prop="departureCity" label="出发城市" width="100" sortable />
        <el-table-column prop="arrivalCity" label="到达城市" width="100" sortable />
        <el-table-column label="航线" width="140">
          <template #default="{ row }">
            <span class="route-cell">
              {{ row.departureCity }}
              <el-icon :size="14" color="#909399"><Right /></el-icon>
              {{ row.arrivalCity }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="aircraftModel" label="飞机型号" width="140" />
        <el-table-column prop="price" label="票价(元)" width="110" align="right" sortable>
          <template #default="{ row }">
            <span class="price-cell">¥{{ Number(row.price).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="punctualityRate" label="准点率" width="110" align="center" sortable>
          <template #default="{ row }">
            <el-tag
              :type="getRateType(row.punctualityRate)"
              effect="dark"
              size="small"
              round
            >
              {{ row.punctualityRate }}%
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="airline" label="航空公司" min-width="150" sortable />
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <FlightDialog
      v-model="dialogVisible"
      :flight="currentFlight"
      :is-edit="isEditMode"
      @confirm="handleDialogConfirm"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Edit, Delete, Right } from '@element-plus/icons-vue'
import { flightApi } from '../api/flight'
import SearchBar from '../components/SearchBar.vue'
import FlightDialog from '../components/FlightDialog.vue'

const flights = ref([])
const selectedFlight = ref(null)
const dialogVisible = ref(false)
const isEditMode = ref(false)
const currentFlight = ref(null)
const loading = ref(false)
const tableRef = ref(null)
const searchBarRef = ref(null)

const headerStyle = {
  background: '#fafafa',
  color: '#303133',
  fontWeight: '600',
  fontSize: '13px'
}

/** 加载全部航班 */
async function loadFlights() {
  try {
    loading.value = true
    const res = await flightApi.getAllFlights()
    flights.value = res.data || []
    selectedFlight.value = null
  } catch (e) {
    ElMessage.error('加载航班数据失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

/** 搜索航班 */
async function handleSearch(keyword) {
  if (!keyword.trim()) {
    await loadFlights()
    return
  }
  try {
    loading.value = true
    const res = await flightApi.searchFlights(keyword)
    flights.value = res.data || []
    selectedFlight.value = null
    if (!flights.value.length) {
      ElMessage.info('未找到匹配的航班记录')
    } else {
      ElMessage.success(`找到 ${flights.value.length} 条匹配记录`)
    }
  } catch (e) {
    ElMessage.error('搜索失败: ' + e.message)
  } finally {
    loading.value = false
  }
}

/** 选中行 */
function handleSelect(row) {
  selectedFlight.value = row
}

function handleCurrentChange(row) {
  selectedFlight.value = row
}

/** 打开添加对话框 */
function openAddDialog() {
  isEditMode.value = false
  currentFlight.value = null
  dialogVisible.value = true
}

/** 打开编辑对话框 */
function openEditDialog() {
  if (!selectedFlight.value) {
    ElMessage.warning('请先在表格中选择一个航班')
    return
  }
  isEditMode.value = true
  currentFlight.value = { ...selectedFlight.value }
  dialogVisible.value = true
}

/** 删除航班 */
async function handleDelete() {
  if (!selectedFlight.value) {
    ElMessage.warning('请先在表格中选择一个航班')
    return
  }
  const f = selectedFlight.value
  try {
    await ElMessageBox.confirm(
      `确定要删除航班「${f.flightNumber}」(${f.departureCity} → ${f.arrivalCity}) 吗？此操作不可撤销。`,
      '⚠️ 确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger'
      }
    )
    await flightApi.deleteFlight(f.id)
    ElMessage.success(`航班 ${f.flightNumber} 已成功删除`)
    await loadFlights()
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败: ' + e.message)
    }
  }
}

/** 对话框确认 */
async function handleDialogConfirm(formData) {
  try {
    if (isEditMode.value) {
      await flightApi.updateFlight(currentFlight.value.id, formData)
      ElMessage.success('航班修改成功')
    } else {
      await flightApi.addFlight(formData)
      ElMessage.success('航班添加成功')
    }
    dialogVisible.value = false
    await loadFlights()
  } catch (e) {
    ElMessage.error((isEditMode.value ? '修改' : '添加') + '失败: ' + e.message)
  }
}

/** 准点率标签颜色 */
function getRateType(rate) {
  if (rate >= 95) return 'success'
  if (rate >= 85) return 'warning'
  return 'danger'
}

onMounted(() => {
  loadFlights()
})
</script>

<style scoped>
.flight-manage {
  max-width: 1400px;
}

.page-title {
  margin-bottom: 20px;
}

.page-title h2 {
  font-size: 22px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 4px;
}

.title-desc {
  font-size: 13px;
  color: #909399;
}

/* 工具栏 */
.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 16px;
}

.toolbar-right {
  display: flex;
  gap: 8px;
  flex-shrink: 0;
}

/* 表格卡片 */
.table-card {
  border-radius: 12px;
}

.table-stats {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 0 16px 0;
  font-size: 13px;
  color: #909399;
}

.loading-wrap {
  padding: 40px 20px;
}

/* 表格内容样式 */
.duration-cell {
  color: #606266;
  font-weight: 500;
}

.route-cell {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
}

.price-cell {
  color: #e6a23c;
  font-weight: 600;
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 768px) {
  .toolbar {
    flex-direction: column;
  }

  .toolbar-right {
    width: 100%;
    justify-content: flex-end;
  }

  .toolbar-right .el-button {
    font-size: 13px;
    padding: 8px 12px;
  }
}
</style>
