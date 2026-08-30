/**
 * 应用全局配置常量
 */

export const APP_CONFIG = {
  name: '航空公司航班查询系统',
  version: '2.1.0',
  backendUrl: '/api',
}

/** 准点率等级配置 */
export const PUNCTUALITY_LEVELS = {
  excellent: { min: 95, label: '优秀', type: 'success' },
  good:      { min: 85, label: '良好', type: 'warning' },
  poor:      { min: 0,  label: '较差', type: 'danger' }
}

/** 获取准点率标签类型 */
export function getPunctualityType(rate) {
  if (rate >= 95) return 'success'
  if (rate >= 85) return 'warning'
  return 'danger'
}

/** AI 建议问题 */
export const AI_SUGGESTIONS = [
  '📊 分析当前航班数据',
  '🔍 查找从北京出发的航班',
  '✈️ 哪家航空公司准点率最高？',
  '💰 最便宜的航班是哪班？',
  '📋 最热门的航线是哪些？'
]

/** 表格列配置 */
export const FLIGHT_COLUMNS = [
  { prop: 'id', label: 'ID', width: 60 },
  { prop: 'flightNumber', label: '航班编号', width: 115 },
  { prop: 'departureTime', label: '起飞时间', width: 160 },
  { prop: 'duration', label: '飞行时长(分)', width: 110 },
  { prop: 'departureCity', label: '出发城市', width: 100 },
  { prop: 'arrivalCity', label: '到达城市', width: 100 },
  { prop: 'aircraftModel', label: '飞机型号', width: 140 },
  { prop: 'price', label: '票价(元)', width: 110 },
  { prop: 'punctualityRate', label: '准点率(%)', width: 110 },
  { prop: 'airline', label: '航空公司', minWidth: 150 }
]
