import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { flightApi } from '../api/flight'

/**
 * 航班数据状态管理 (Pinia)
 *
 * 集中管理航班 CRUD 状态，视图层只需消费此 Store
 */
export const useFlightStore = defineStore('flight', () => {
  // ==================== State ====================
  const flights = ref([])
  const loading = ref(false)
  const error = ref(null)
  const selectedFlight = ref(null)
  const searchKeyword = ref('')

  // ==================== Getters ====================
  const totalFlights = computed(() => flights.value.length)

  const avgPrice = computed(() => {
    if (!flights.value.length) return 0
    return flights.value.reduce((s, f) => s + f.price, 0) / flights.value.length
  })

  const avgPunctuality = computed(() => {
    if (!flights.value.length) return 0
    return flights.value.reduce((s, f) => s + f.punctualityRate, 0) / flights.value.length
  })

  const airlineCount = computed(() =>
    new Set(flights.value.map(f => f.airline)).size
  )

  const airlineDistribution = computed(() => {
    const map = {}
    flights.value.forEach(f => {
      map[f.airline] = (map[f.airline] || 0) + 1
    })
    return Object.entries(map).map(([name, value]) => ({ name, value }))
  })

  // ==================== Actions ====================
  async function loadFlights() {
    loading.value = true
    error.value = null
    try {
      const res = await flightApi.getAllFlights()
      flights.value = res.data || []
      selectedFlight.value = null
    } catch (e) {
      error.value = e.message
      throw e
    } finally {
      loading.value = false
    }
  }

  async function searchFlights(keyword) {
    if (!keyword?.trim()) return loadFlights()
    loading.value = true
    error.value = null
    searchKeyword.value = keyword
    try {
      const res = await flightApi.searchFlights(keyword)
      flights.value = res.data || []
      selectedFlight.value = null
    } catch (e) {
      error.value = e.message
      throw e
    } finally {
      loading.value = false
    }
  }

  async function addFlight(flight) {
    const saved = (await flightApi.addFlight(flight)).data
    await loadFlights()
    return saved
  }

  async function updateFlight(id, flight) {
    const updated = (await flightApi.updateFlight(id, flight)).data
    await loadFlights()
    return updated
  }

  async function deleteFlight(id) {
    await flightApi.deleteFlight(id)
    await loadFlights()
  }

  function selectFlight(flight) {
    selectedFlight.value = flight
  }

  function clearSelection() {
    selectedFlight.value = null
  }

  return {
    // state
    flights, loading, error, selectedFlight, searchKeyword,
    // getters
    totalFlights, avgPrice, avgPunctuality, airlineCount, airlineDistribution,
    // actions
    loadFlights, searchFlights, addFlight, updateFlight, deleteFlight,
    selectFlight, clearSelection
  }
})
