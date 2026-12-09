import { Navigate, useLocation } from 'react-router-dom'
import LoadingState from '../components/LoadingState.jsx'
import { useAuth } from '../contexts/useAuth.js'

function PrivateRoute({ children, allowedRoles }) {
  const { isAuthenticated, loading, sessionError, user } = useAuth()
  const location = useLocation()

  if (loading) {
    return <LoadingState>Verificando sua sessão...</LoadingState>
  }

  if (!isAuthenticated) {
    return (
      <Navigate
        to="/login"
        state={{ from: location, ...(sessionError && { message: sessionError }) }}
        replace
      />
    )
  }

  if (allowedRoles?.length && !allowedRoles.includes(user.role)) {
    return <Navigate to="/" replace />
  }

  return children
}

export default PrivateRoute
