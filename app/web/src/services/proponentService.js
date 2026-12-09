import api from './api.js'

export async function getById(id) {
  const { data } = await api.get(`/api/v1/proponents/${id}`)
  return data
}

export async function update(id, payload) {
  const { data } = await api.put(`/api/v1/proponents/${id}`, payload)
  return data
}

const proponentService = { getById, update }

export default proponentService
