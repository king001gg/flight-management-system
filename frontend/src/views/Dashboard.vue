<template>
  <div class="dashboard">
    <div class="page-title">
      <h2>📊 数据工作台</h2>
      <span class="title-desc">航班数据概览与分析</span>
    </div>

    <el-row :gutter="16" class="stat-row">
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard label="航班总数" :value="store.totalFlights" unit="架次"
          icon="Promotion" icon-color="#409eff" icon-bg="#ecf5ff" :trend="8.2" :precision="0" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard label="平均票价" :value="store.avgPrice" unit="元"
          icon="Money" icon-color="#e6a23c" icon-bg="#fdf6ec" :trend="-2.5" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard label="平均准点率" :value="store.avgPunctuality" unit="%"
          icon="AlarmClock" icon-color="#67c23a" icon-bg="#f0f9eb" :trend="3.1" />
      </el-col>
      <el-col :xs="24" :sm="12" :lg="6">
        <StatCard label="航空公司" :value="store.airlineCount" unit="家"
          icon="OfficeBuilding" icon-color="#909399" icon-bg="#f4f4f5" :precision="0" />
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header"><span>🏢 航空公司分布</span><el-tag size="small" type="info">环形图</el-tag></div>
          </template>
          <div ref="pieRef" class="chart-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header"><span>💰 航线票价对比</span><el-tag size="small" type="warning">柱状图</el-tag></div>
          </template>
          <div ref="barRef" class="chart-box"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header"><span>🎯 准点率仪表盘</span><el-tag size="small" type="success">仪表盘</el-tag></div>
          </template>
          <div ref="gaugeRef" class="chart-box gauge-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header"><span>⏱ 飞行时长分布</span><el-tag size="small">柱状图</el-tag></div>
          </template>
          <div ref="durationRef" class="chart-box gauge-box"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :md="8">
        <el-card shadow="never" class="chart-card">
          <template #header>
            <div class="card-header"><span>📋 最新航班</span><el-tag size="small" type="primary">TOP 6</el-tag></div>
          </template>
          <div class="recent-list">
            <div v-for="(f, i) in recentFlights" :key="f.id" class="recent-item">
              <span class="idx">{{ i + 1 }}</span>
              <div class="info">
                <span class="route">{{ f.departureCity }} → {{ f.arrivalCity }}</span>
                <span class="num">{{ f.flightNumber }}</span>
              </div>
              <el-tag :type="getPunctualityType(f.punctualityRate)" size="small">{{ f.punctualityRate }}%</el-tag>
            </div>
            <el-empty v-if="!recentFlights.length" description="暂无数据" :image-size="60" />
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div class="ai-quick-bar">
      <el-alert title="💡 AI 航班助手" type="info" :closable="false" show-icon
        description="用自然语言查询航班数据、分析统计信息">
        <template #default>
          <div class="ai-chips">
            <el-tag v-for="q in AI_SUGGESTIONS" :key="q" class="ai-chip"
              type="primary" effect="plain" @click="openChat(q)">{{ q }}</el-tag>
          </div>
        </template>
      </el-alert>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { useFlightStore } from '../stores/flightStore'
import { useChart } from '../composables/useChart'
import { getPunctualityType, AI_SUGGESTIONS } from '../config'
import StatCard from '../components/StatCard.vue'

const store = useFlightStore()
const { initChart, onMounted: onChartMounted } = useChart()

const pieRef = ref(null), barRef = ref(null)
const gaugeRef = ref(null), durationRef = ref(null)

const recentFlights = computed(() =>
  [...store.flights].sort((a, b) => b.id - a.id).slice(0, 6))

function openChat(q) {
  window.dispatchEvent(new CustomEvent('ai-chat-open', { detail: { query: q } }))
}

function initCharts() {
  const colors = ['#409eff','#67c23a','#e6a23c','#f56c6c','#909399','#b37feb','#36cfc9','#ff85c0']

  // 环形图
  initChart(pieRef.value, {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
    legend: { bottom: 0, textStyle: { fontSize: 12 } },
    color: colors,
    series: [{
      type: 'pie', radius: ['55%','80%'], center: ['50%','45%'],
      itemStyle: { borderRadius: 6, borderColor: '#fff', borderWidth: 3 },
      label: { formatter: '{b}\n{d}%', fontSize: 11 },
      emphasis: { label: { fontSize: 16, fontWeight: 'bold' } },
      data: store.airlineDistribution
    }]
  })

  // 柱状图
  const routeMap = {}
  store.flights.forEach(f => {
    const k = `${f.departureCity}→${f.arrivalCity}`
    if (!routeMap[k]) routeMap[k] = []
    routeMap[k].push(f.price)
  })
  const routes = Object.keys(routeMap)
  const avgs = routes.map(r => +(routeMap[r].reduce((a,b)=>a+b,0)/routeMap[r].length).toFixed(2))

  initChart(barRef.value, {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' },
      formatter: p => `${p[0].name}<br/>均价: ¥${p[0].value}` },
    grid: { left: '3%', right: '8%', bottom: '3%', top: '8%', containLabel: true },
    xAxis: { type: 'category', data: routes, axisLabel: { rotate: 30, fontSize: 10 } },
    yAxis: { type: 'value', name: '票价(元)', axisLabel: { formatter: '¥{value}' } },
    series: [{
      type: 'bar', data: avgs, barWidth: '50%',
      itemStyle: { borderRadius: [6,6,0,0],
        color: new echarts.graphic.LinearGradient(0,0,0,1,
          [{ offset: 0, color: '#409eff' },{ offset: 1, color: '#79bbff' }]) },
      label: { show: true, position: 'top', formatter: '¥{c}', fontSize: 10 }
    }]
  })

  // 仪表盘
  initChart(gaugeRef.value, {
    series: [{
      type: 'gauge', startAngle: 210, endAngle: -30, center: ['50%','55%'], radius: '90%',
      axisLine: { lineStyle: { width: 18,
        color: [[0.6,'#f56c6c'],[0.85,'#e6a23c'],[0.95,'#67c23a'],[1,'#409eff']] } },
      pointer: { length: '60%', width: 6, itemStyle: { color: '#303133' } },
      detail: { valueAnimation: true, fontSize: 28, fontWeight: 'bold',
        offsetCenter: [0,'50%'], formatter: '{value}%' },
      data: [{ value: +store.avgPunctuality.toFixed(1), name: '平均准点率' }]
    }]
  })

  // 时长分布
  const bins = { '≤60min':0, '61-120':0, '121-180':0, '181-240':0, '>240':0 }
  store.flights.forEach(f => {
    if (f.duration<=60) bins['≤60min']++
    else if (f.duration<=120) bins['61-120']++
    else if (f.duration<=180) bins['121-180']++
    else if (f.duration<=240) bins['181-240']++
    else bins['>240']++
  })
  initChart(durationRef.value, {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '5%', bottom: '3%', top: '8%', containLabel: true },
    xAxis: { type: 'category', data: Object.keys(bins), axisLabel: { fontSize: 10 } },
    yAxis: { type: 'value', name: '架次', minInterval: 1 },
    series: [{
      type: 'bar', data: Object.values(bins), barWidth: '55%',
      itemStyle: { borderRadius: [6,6,0,0],
        color: new echarts.graphic.LinearGradient(0,0,0,1,
          [{ offset: 0, color: '#67c23a' },{ offset: 1, color: '#b3e19d' }]) },
      label: { show: true, position: 'top', fontSize: 11, fontWeight: 'bold' }
    }]
  })
}

onMounted(async () => {
  onChartMounted()
  await store.loadFlights()
  await nextTick()
  initCharts()
})
</script>

<style scoped>
.dashboard { max-width: 1400px }
.page-title { margin-bottom: 20px }
.page-title h2 { font-size: 22px; font-weight: 700; color: #303133; margin-bottom: 4px }
.title-desc { font-size: 13px; color: #909399 }
.stat-row { margin-bottom: 16px }
.chart-row { margin-bottom: 16px }
.chart-card { border-radius: 12px }
.chart-card :deep(.el-card__header) { padding: 14px 20px; border-bottom: 1px solid #f0f0f0 }
.card-header { display: flex; justify-content: space-between; align-items: center; font-weight: 600; font-size: 15px }
.chart-box { width: 100%; height: 340px }
.gauge-box { height: 260px }
.recent-list { display: flex; flex-direction: column }
.recent-item { display: flex; align-items: center; gap: 10px; padding: 10px 0; border-bottom: 1px solid #f5f5f5 }
.recent-item:last-child { border-bottom: none }
.idx { width: 24px; height: 24px; border-radius: 6px; background: #f0f2f5; display: flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 700; color: #909399 }
.info { flex: 1; display: flex; flex-direction: column }
.route { font-size: 14px; font-weight: 500; color: #303133 }
.num { font-size: 12px; color: #909399 }
.ai-quick-bar { margin-top: 16px }
.ai-chips { display: flex; flex-wrap: wrap; gap: 8px; margin-top: 8px }
.ai-chip { cursor: pointer; transition: all .2s }
.ai-chip:hover { transform: translateY(-1px); box-shadow: 0 2px 8px rgba(64,158,255,.2) }
@media (max-width: 768px) { .chart-box { height: 260px } }
</style>
