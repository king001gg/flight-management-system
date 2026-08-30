import { apiClient } from './client'

export const flightApi = {
  getAllFlights()     { return apiClient.get('/flights') },
  getFlightById(id)   { return apiClient.get(`/flights/${id}`) },
  searchFlights(kw)   { return apiClient.get('/flights/search', { params: { keyword: kw } }) },
  addFlight(flight)   { return apiClient.post('/flights', flight) },
  updateFlight(id, f) { return apiClient.put(`/flights/${id}`, f) },
  deleteFlight(id)    { return apiClient.delete(`/flights/${id}`) }
}
