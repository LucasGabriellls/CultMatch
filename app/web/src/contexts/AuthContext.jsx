import {
  useCallback,
  useEffect,
  useMemo,
  useState,
} from 'react'
import authService from '../services/authService.js'
import { API_UNAVAILABLE_MESSAGE } from '../services/api.js'
import AuthContext from './authContext.js'

const TOKEN_KEY = 'cultmatch_token'

function getStoredToken() {
  return typeof localStorage === 'undefined'
    ? null
    : localStorage.getItem(TOKEN_KEY)
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [token, setToken] = useState(getStoredToken)
  const [loading, setLoading] = useState(true)
  const [sessionError, setSessionError] = useState('')

  const clearAuth = useCallback(() => {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem(TOKEN_KEY)
    }
    setToken(null)
    setUser(null)
    setLoading(false)
    setSessionError('')
  }, [])

  const authenticateWithToken = useCallback(
    async (nextToken) => {
      if (!nextToken) {
        throw new Error('A resposta de autenticação não incluiu um token.')
      }

      localStorage.setItem(TOKEN_KEY, nextToken)
      setToken(nextToken)
      setSessionError('')

      try {
        const authenticatedUser = await authService.getMe()
        setUser(authenticatedUser)
        return authenticatedUser
      } catch (error) {
        clearAuth()
        throw error
      }
    },
    [clearAuth],
  )

  useEffect(() => {
    let active = true

    async function restoreSession() {
      const savedToken = getStoredToken()
      setToken(savedToken)

      if (!savedToken) {
        setLoading(false)
        return
      }

      try {
        const currentUser = await authService.getMe()
        if (active) {
          setUser(currentUser)
        }
      } catch (requestError) {
        if (active) {
          clearAuth()
          if (requestError?.code === 'ERR_NETWORK') {
            setSessionError(API_UNAVAILABLE_MESSAGE)
          }
        }
      } finally {
        if (active) {
          setLoading(false)
        }
      }
    }

    restoreSession()

    return () => {
      active = false
    }
  }, [clearAuth])

  const login = useCallback(
    async (credentials) => {
      setSessionError('')
      const response = await authService.login(credentials)
      return authenticateWithToken(response?.token)
    },
    [authenticateWithToken],
  )

  const register = useCallback(
    async (payload) => {
      setSessionError('')
      const response = await authService.register(payload)
      if (response?.token) {
        await authenticateWithToken(response.token)
      }
      return response
    },
    [authenticateWithToken],
  )

  const logout = useCallback(() => {
    clearAuth()
  }, [clearAuth])

  const value = useMemo(
    () => ({
      user,
      token,
      loading,
      sessionError,
      isAuthenticated: Boolean(token && user),
      isProponent: user?.role === 'PROPONENT',
      isCurator: user?.role === 'CURATOR',
      login,
      register,
      logout,
    }),
    [user, token, loading, sessionError, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
