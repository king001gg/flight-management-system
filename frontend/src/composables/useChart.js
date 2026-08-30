import { ref, onUnmounted } from 'vue'
import * as echarts from 'echarts'

/**
 * ECharts 组合式函数
 *
 * 封装图表初始化、响应式缩放、自动清理
 */
export function useChart() {
  const instances = []

  /** 初始化图表 */
  function initChart(el, options) {
    if (!el) return null
    const chart = echarts.init(el)
    chart.setOption(options)
    instances.push(chart)
    return chart
  }

  /** 响应式缩放 */
  function handleResize() {
    instances.forEach(c => c?.resize())
  }

  /** 注册/注销 resize 监听 */
  function onMounted() {
    window.addEventListener('resize', handleResize)
  }

  onUnmounted(() => {
    window.removeEventListener('resize', handleResize)
    instances.forEach(c => c?.dispose())
  })

  return { initChart, onMounted, instances }
}
