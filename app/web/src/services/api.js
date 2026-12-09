import axios from 'axios'

export const API_UNAVAILABLE_MESSAGE =
  'Não foi possível conectar ao servidor do CultMatch. Verifique sua conexão e se a API está disponível, e tente novamente.'

const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080',
})

api.interceptors.request.use((config) => {
  if (typeof localStorage !== 'undefined') {
    const token = localStorage.getItem('cultmatch_token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
  }

  return config
})

function formatFieldErrors(errors) {
  if (!errors || typeof errors !== 'object') {
    return ''
  }

  if (Array.isArray(errors)) {
    return errors
      .map((error) => {
        if (typeof error === 'string') {
          return error
        }
        if (!error || typeof error !== 'object') {
          return ''
        }

        const field = error.field ?? error.name ?? error.property
        const message = error.defaultMessage ?? error.message ?? error.detail
        return field && message ? `${field}: ${message}` : message ?? ''
      })
      .filter(Boolean)
      .join('; ')
  }

  return Object.entries(errors)
    .map(([field, message]) => {
      const fieldMessage = Array.isArray(message) ? message.join(', ') : message
      return fieldMessage ? `${field}: ${fieldMessage}` : ''
    })
    .filter(Boolean)
    .join('; ')
}

api.interceptors.response.use(
  (response) => response,
  (error) => {
    const response = error?.response
    const rawData = response?.data
    const problem = rawData && typeof rawData === 'object' ? rawData : {}
    const title = typeof problem.title === 'string' ? problem.title : ''
    const detail = typeof problem.detail === 'string' ? problem.detail : ''
    const fieldErrors = formatFieldErrors(problem.errors ?? problem.fieldErrors)
    const problemMessage = [title, detail].filter(Boolean).join(': ')
    const isNetworkError = !response && error?.code !== 'ERR_CANCELED'
    const message = [
      isNetworkError
        ? API_UNAVAILABLE_MESSAGE
        : problemMessage || error?.message || 'Erro ao realizar a requisição.',
      fieldErrors && `Campos: ${fieldErrors}`,
    ]
      .filter(Boolean)
      .join(' ')

    const normalizedError = new Error(message)
    normalizedError.status = problem.status ?? response?.status
    normalizedError.rawData = rawData
    normalizedError.code = error?.code

    return Promise.reject(normalizedError)
  },
)

export default api
