import { demoAppointments, demoAvailabilityBlocks, demoBreaks, demoBusiness, demoBusinessHours, demoClients, demoEmployees, demoServices } from '../mocks/agendixData'

const STORAGE_KEY = 'agendix.demo.store.v1'
const clone = (value) => JSON.parse(JSON.stringify(value))

const createInitialStore = () => ({
  businesses: {
    [demoBusiness.id]: {
      business: clone(demoBusiness), clients: clone(demoClients), employees: clone(demoEmployees), services: clone(demoServices),
      appointments: clone(demoAppointments), businessHours: clone(demoBusinessHours), breaks: clone(demoBreaks), availabilityBlocks: clone(demoAvailabilityBlocks),
    },
  },
})

const readStore = () => {
  if (typeof window === 'undefined') return createInitialStore()
  const stored = window.localStorage.getItem(STORAGE_KEY)
  if (!stored) {
    const initial = createInitialStore()
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(initial))
    return initial
  }
  try {
    const parsed = JSON.parse(stored)
    let changed = false
    Object.values(parsed.businesses || {}).forEach((business) => {
      business.clients = (business.clients || []).map((client) => {
        if (client.businessId && client.createdAt && client.updatedAt) return client
        changed = true
        const createdAt = client.createdAt || new Date().toISOString()
        return { ...client, businessId: client.businessId || business.business?.id, createdAt, updatedAt: client.updatedAt || createdAt }
      })
      business.appointments = (business.appointments || []).map((appointment) => {
        if (appointment.history?.length) return appointment
        changed = true
        return { ...appointment, history: [{ id: `history-initial-${appointment.id}`, action: 'Cita registrada', at: appointment.start }] }
      })
    })
    if (changed) window.localStorage.setItem(STORAGE_KEY, JSON.stringify(parsed))
    return parsed
  } catch {
    const initial = createInitialStore()
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(initial))
    return initial
  }
}

export const getBusinessStore = (businessId = demoBusiness.id) => readStore().businesses[businessId] || null

export const updateBusinessStore = (businessId, updater) => {
  const store = readStore()
  if (!store.businesses[businessId]) throw new Error('El negocio no está disponible.')
  store.businesses[businessId] = updater(clone(store.businesses[businessId]))
  window.localStorage.setItem(STORAGE_KEY, JSON.stringify(store))
  return store.businesses[businessId]
}

export { STORAGE_KEY }
