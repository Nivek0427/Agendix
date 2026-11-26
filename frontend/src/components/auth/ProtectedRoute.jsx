import { Navigate, Outlet } from 'react-router-dom'

export function ProtectedRoute({ enabled = false }) {
  if (!enabled) {
    return <Outlet />
  }

  return <Navigate to="/login" replace />
}
