import { createContext, useContext, useMemo, useState } from 'react'
import {
  authenticateMockUser,
  clearMockSession,
  getMockSession,
  saveMockSession,
} from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(getMockSession)

  const value = useMemo(
    () => ({
      user,
      isAuthenticated: Boolean(user),
      login(email, password, remember) {
        const authenticatedUser = authenticateMockUser(email, password)
        saveMockSession(authenticatedUser, remember)
        setUser(authenticatedUser)
        return authenticatedUser
      },
      logout() {
        clearMockSession()
        setUser(null)
      },
    }),
    [user],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)

  if (!context) {
    throw new Error('useAuth debe utilizarse dentro de AuthProvider.')
  }

  return context
}
