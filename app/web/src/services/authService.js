import api from './api.js'

export async function login(credentials) {
  const { data } = await api.post('/api/v1/auth/login', credentials)
  return data
}

export async function register(payload) {
  const { data } = await api.post('/api/v1/auth/register', payload)
  return data
}

export async function getMe() {
  const { data } = await api.get('/api/v1/auth/me')
  return data
}

const authService = { login, register, getMe }

export default authService
