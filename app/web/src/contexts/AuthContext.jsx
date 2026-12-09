import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
} from 'react'
import authService from '../services/authService.js'

const TOKEN_KEY = 'cultmatch_token'
const AuthContext = createContext(null)

function getStoredToken() {
  return typeof localStorage === 'undefined'
    ? null
    : localStorage.getItem(TOKEN_KEY)
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [token, setToken] = useState(getStoredToken)
  const [loading, setLoading] = useState(true)

  const clearAuth = useCallback(() => {
    if (typeof localStorage !== 'undefined') {
      localStorage.removeItem(TOKEN_KEY)
    }
    setToken(null)
    setUser(null)
    setLoading(false)
  }, [])

  const authenticateWithToken = useCallback(
    async (nextToken) => {
      if (!nextToken) {
        throw new Error('A resposta de autenticação não incluiu um token.')
      }

      localStorage.setItem(TOKEN_KEY, nextToken)
      setToken(nextToken)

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
      } catch {
        if (active) {
          clearAuth()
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
      const response = await authService.login(credentials)
      return authenticateWithToken(response?.token)
    },
    [authenticateWithToken],
  )

  const register = useCallback(
    async (payload) => {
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
      isAuthenticated: Boolean(token && user),
      isProponent: user?.role === 'PROPONENT',
      isCurator: user?.role === 'CURATOR',
      login,
      register,
      logout,
    }),
    [user, token, loading, login, register, logout],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth deve ser usado dentro de AuthProvider.')
  }
  return context
}
