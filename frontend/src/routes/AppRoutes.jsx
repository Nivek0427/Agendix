import { Navigate, Route, Routes } from 'react-router-dom'
import { ProtectedRoute } from '../components/auth/ProtectedRoute'
import { InicioProvisional } from '../pages/InicioProvisional'
import { LoginProvisional } from '../pages/LoginProvisional'

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<InicioProvisional />} />
      <Route path="/login" element={<LoginProvisional />} />
      <Route element={<ProtectedRoute />}>
        <Route path="/dashboard" element={<InicioProvisional />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
