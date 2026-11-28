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
      business.services = (business.services || []).map((service) => {
        const demoService = demoServices.find((item) => item.id === service.id)
        const next = { description: !('description' in service) ? (demoService?.description || '') : service.description, active: true, ...service }
        if (!('description' in service) || !('active' in service)) changed = true
        return next
      })
      business.employees = (business.employees || []).map((employee) => {
        const next = { phone: '', serviceIds: [], active: true, workDays: [], workStart: null, workEnd: null, ...employee }
        if (!('phone' in employee) || !('active' in employee) || !('serviceIds' in employee)) changed = true
        if (!employee.workSchedule) {
          next.workSchedule = Array.from({ length: 7 }, (_, dayOfWeek) => ({ dayOfWeek, enabled: next.workDays.includes(dayOfWeek), start: next.workDays.includes(dayOfWeek) ? next.workStart : null, end: next.workDays.includes(dayOfWeek) ? next.workEnd : null }))
          changed = true
        }
        return next
      })
      business.clients = (business.clients || []).map((client) => {
        if (client.businessId && client.createdAt && client.updatedAt) return client
        changed = true
        const createdAt = client.createdAt || new Date().toISOString()
        return { ...client, businessId: client.businessId || business.business?.id, createdAt, updatedAt: client.updatedAt || createdAt }
      })
      business.appointments = (business.appointments || []).map((appointment) => {
        const service = business.services.find((item) => item.id === appointment.serviceId)
        const next = { ...appointment }
        if (!appointment.history?.length) { next.history = [{ id: `history-initial-${appointment.id}`, action: 'Cita registrada', at: appointment.start }]; changed = true }
        if (next.serviceDurationMinutes == null && service) { next.serviceDurationMinutes = service.durationMinutes; changed = true }
        if (next.servicePrice == null && service) { next.servicePrice = service.price; changed = true }
        return next
      })
      business.availabilityBlocks = (business.availabilityBlocks || []).map((block) => {
        if (block.startAt && block.endAt) return block
        changed = true
        const date = block.date || new Date().toISOString().slice(0, 10)
        return { ...block, startAt: new Date(`${date}T${block.start}:00`).toISOString(), endAt: new Date(`${date}T${block.end}:00`).toISOString() }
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
