import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom'
import CuratorshipPage from '../pages/CuratorshipPage.jsx'
import FundingCallDetailsPage from '../pages/FundingCallDetailsPage.jsx'
import HomePage from '../pages/HomePage.jsx'
import LoginPage from '../pages/LoginPage.jsx'
import MyMatchesPage from '../pages/MyMatchesPage.jsx'
import ProfilePage from '../pages/ProfilePage.jsx'
import RegisterPage from '../pages/RegisterPage.jsx'
import PrivateRoute from './PrivateRoute.jsx'

function AppRoutes() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/editais/:id" element={<FundingCallDetailsPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/register" element={<RegisterPage />} />
        <Route
          path="/perfil"
          element={
            <PrivateRoute allowedRoles={['PROPONENT']}>
              <ProfilePage />
            </PrivateRoute>
          }
        />
        <Route
          path="/meus-matches"
          element={
            <PrivateRoute allowedRoles={['PROPONENT']}>
              <MyMatchesPage />
            </PrivateRoute>
          }
        />
        <Route
          path="/curadoria"
          element={
            <PrivateRoute allowedRoles={['CURATOR']}>
              <CuratorshipPage />
            </PrivateRoute>
          }
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  )
}

export default AppRoutes
