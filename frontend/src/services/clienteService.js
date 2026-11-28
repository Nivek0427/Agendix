import { demoBusiness } from '../mocks/agendixData'
import { getBusinessStore, updateBusinessStore } from './storageService'

const uid = (prefix) => `${prefix}-${typeof crypto !== 'undefined' && crypto.randomUUID ? crypto.randomUUID() : `${Date.now()}-${Math.random().toString(16).slice(2)}`}`
export const normalizePhone = (value = '') => { const digits = value.replace(/\D/g, ''); return digits.startsWith('57') && digits.length === 12 ? digits.slice(2) : digits }
export const formatPhone = (value = '') => { const digits = normalizePhone(value); return digits.length === 10 ? `${digits.slice(0, 3)} ${digits.slice(3, 6)} ${digits.slice(6)}` : value }
export const validateClient = ({ name, phone, email = '' }) => {
  if (!name?.trim()) throw new Error('El nombre completo es obligatorio.')
  const normalizedPhone = normalizePhone(phone)
  if (!/^\d{7,10}$/.test(normalizedPhone)) throw new Error('Ingresa un teléfono válido.')
  if (email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) throw new Error('El correo electrónico no tiene un formato válido.')
  return normalizedPhone
}

export const getClients = (businessId = demoBusiness.id) => getBusinessStore(businessId)?.clients || []
export const getClientById = (id, businessId = demoBusiness.id) => getClients(businessId).find((client) => client.id === id) || null

export const createClient = ({ name, phone, email = '', businessId = demoBusiness.id }) => {
  const normalizedPhone = validateClient({ name, phone, email }); const data = getBusinessStore(businessId)
  if (!data) throw new Error('El negocio no está disponible.')
  if (data.clients.some((client) => normalizePhone(client.phone) === normalizedPhone)) throw new Error('Ya existe un cliente con ese teléfono en este negocio.')
  const now = new Date().toISOString(); const client = { id: uid('client'), businessId, name: name.trim(), phone: formatPhone(phone), email: email.trim(), createdAt: now, updatedAt: now }
  updateBusinessStore(businessId, (current) => ({ ...current, clients: [...current.clients, client] })); return client
}

export const updateClient = ({ id, name, phone, email = '', businessId = demoBusiness.id }) => {
  const normalizedPhone = validateClient({ name, phone, email }); const data = getBusinessStore(businessId); const current = data?.clients.find((client) => client.id === id)
  if (!current) throw new Error('El cliente no pertenece al negocio actual.')
  if (data.clients.some((client) => client.id !== id && normalizePhone(client.phone) === normalizedPhone)) throw new Error('Ya existe otro cliente con ese teléfono en este negocio.')
  const updated = { ...current, name: name.trim(), phone: formatPhone(phone), email: email.trim(), updatedAt: new Date().toISOString() }
  updateBusinessStore(businessId, (store) => ({ ...store, clients: store.clients.map((client) => client.id === id ? updated : client) })); return updated
}

export const getClientHistory = (clientId, businessId = demoBusiness.id) => {
  const data = getBusinessStore(businessId); if (!data) return []
  return data.appointments.filter((appointment) => appointment.clientId === clientId).map((appointment) => ({ ...appointment, client: data.clients.find((client) => client.id === appointment.clientId), employee: data.employees.find((employee) => employee.id === appointment.employeeId), service: data.services.find((service) => service.id === appointment.serviceId) })).sort((a, b) => new Date(b.start) - new Date(a.start))
}
