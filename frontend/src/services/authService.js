import { mockUsers } from '../mocks/authUsers'

const SESSION_KEY = 'agendix.mock.session'

export function authenticateMockUser(email, password) {
  const normalizedEmail = email.trim().toLowerCase()
  const user = mockUsers.find(
    (candidate) => candidate.email === normalizedEmail && candidate.password === password,
  )

  if (!user) {
    throw new Error('Correo electrónico o contraseña incorrectos.')
  }

  const { password: _password, ...safeUser } = user
  return safeUser
}

export function saveMockSession(user, remember = false) {
  const storage = remember ? localStorage : sessionStorage
  storage.setItem(SESSION_KEY, JSON.stringify(user))
}

export function getMockSession() {
  const rawSession = localStorage.getItem(SESSION_KEY) ?? sessionStorage.getItem(SESSION_KEY)
  return rawSession ? JSON.parse(rawSession) : null
}

export function clearMockSession() {
  localStorage.removeItem(SESSION_KEY)
  sessionStorage.removeItem(SESSION_KEY)
}
