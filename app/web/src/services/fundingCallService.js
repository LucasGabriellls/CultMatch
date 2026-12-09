import api from './api.js'

export async function getAll(filters = {}) {
  const params = Object.fromEntries(
    Object.entries(filters).filter(
      ([, value]) => value !== '' && value !== null && value !== undefined,
    ),
  )
  const { data } = await api.get('/api/v1/funding-calls', { params })
  return data
}

export async function getById(id) {
  const { data } = await api.get(`/api/v1/funding-calls/${id}`)
  return data
}

export async function create(payload) {
  const { data } = await api.post('/api/v1/funding-calls', payload)
  return data
}

export async function update(id, payload) {
  const { data } = await api.put(`/api/v1/funding-calls/${id}`, payload)
  return data
}

export async function close(id) {
  const { data } = await api.patch(`/api/v1/funding-calls/${id}/close`)
  return data
}

const fundingCallService = { getAll, getById, create, update, close }

export default fundingCallService
