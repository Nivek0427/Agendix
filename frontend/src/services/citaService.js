import { demoBusiness } from '../mocks/agendixData'
import { addDays, combineDateAndTime, minutesFromTime, toDateKey } from '../utils/dateUtils'
import { getBusinessStore, updateBusinessStore } from './storageService'
import { createClient as createStoredClient } from './clienteService'

const ACTIVE_STATUSES = ['PENDIENTE', 'CONFIRMADA', 'COMPLETADA']
const allowedTransitions = { PENDIENTE: ['CONFIRMADA', 'CANCELADA'], CONFIRMADA: ['COMPLETADA', 'CANCELADA'], CANCELADA: [], COMPLETADA: [] }
const uid = (prefix) => `${prefix}-${typeof crypto !== 'undefined' && crypto.randomUUID ? crypto.randomUUID() : `${Date.now()}-${Math.random().toString(16).slice(2)}`}`
const enrich = (appointment, data) => { const service = data.services.find((item) => item.id === appointment.serviceId); return { ...appointment, client: data.clients.find((item) => item.id === appointment.clientId), employee: data.employees.find((item) => item.id === appointment.employeeId), service: service ? { ...service, durationMinutes: appointment.serviceDurationMinutes ?? service.durationMinutes, price: appointment.servicePrice ?? service.price } : undefined } }
const overlaps = (startA, endA, startB, endB) => minutesFromTime(startA) < minutesFromTime(endB) && minutesFromTime(endA) > minutesFromTime(startB)

export const getAppointments = ({ startDate, endDate, employeeId = 'all', status = 'all', businessId = demoBusiness.id } = {}) => {
  const data = getBusinessStore(businessId)
  if (!data) return []
  const start = startDate ? new Date(startDate) : new Date('2000-01-01')
  const end = endDate ? new Date(endDate) : new Date('2100-01-01')
  end.setHours(23, 59, 59, 999)
  return data.appointments.filter((appointment) => { const date = new Date(appointment.start); return date >= start && date <= end && (employeeId === 'all' || appointment.employeeId === employeeId) && (status === 'all' || appointment.status === status) }).map((appointment) => enrich(appointment, data)).sort((a, b) => new Date(a.start) - new Date(b.start))
}

export const getAppointmentById = (id, businessId = demoBusiness.id) => { const data = getBusinessStore(businessId); const appointment = data?.appointments.find((item) => item.id === id); return appointment ? enrich(appointment, data) : null }
export const getClients = (businessId = demoBusiness.id) => getBusinessStore(businessId)?.clients || []
export const getServices = (businessId = demoBusiness.id) => getBusinessStore(businessId)?.services.filter((service) => service.active !== false) || []
export const getEmployees = (businessId = demoBusiness.id) => getBusinessStore(businessId)?.employees.filter((employee) => employee.active !== false) || []

export const getAvailabilityForWeek = ({ weekStart, employeeId = 'all', businessId = demoBusiness.id }) => { const data = getBusinessStore(businessId); const days = Array.from({ length: 7 }, (_, index) => addDays(weekStart, index)); const blocks = data?.availabilityBlocks.filter((block) => employeeId === 'all' || block.employeeId === employeeId) || []; return { businessHours: data?.businessHours || [], breaks: data?.breaks || [], blocks, days } }

export const getAvailabilityItems = ({ date, time, employeeId = 'all', businessId = demoBusiness.id }) => {
  if (employeeId === 'all') return []
  const data = getBusinessStore(businessId)
  if (!data) return []
  const dayOfWeek = new Date(date).getDay(); const dateKey = toDateKey(date); const timeEnd = minutesFromTime(time) + 60
  const items = [...data.breaks.filter((item) => item.employeeId === employeeId && item.dayOfWeek === dayOfWeek), ...data.availabilityBlocks.filter((item) => item.employeeId === employeeId && ((item.startAt && item.endAt && new Date(item.startAt) < combineDateAndTime(new Date(date), `${String(Math.floor(timeEnd / 60)).padStart(2, '0')}:${String(timeEnd % 60).padStart(2, '0')}`) && new Date(item.endAt) > combineDateAndTime(new Date(date), time)) || item.date === dateKey))]
  return items.filter((item) => minutesFromTime(item.start) < timeEnd && minutesFromTime(item.end) > minutesFromTime(time))
}

export const getActiveOccupancy = (appointments) => appointments.filter((item) => item.status !== 'CANCELADA')

export const getAvailableSlots = ({ date, employeeId, serviceId, excludeAppointmentId, businessId = demoBusiness.id }) => {
  const data = getBusinessStore(businessId); const employee = data?.employees.find((item) => item.id === employeeId && item.active !== false); const service = data?.services.find((item) => item.id === serviceId && item.active !== false)
  if (!data || !employee || !service || !employee.serviceIds.includes(serviceId) || !employee.workStart || !employee.workEnd || !employee.workDays?.length) return []
  const selectedDate = new Date(`${date}T00:00:00`); const businessHours = data.businessHours.find((item) => item.dayOfWeek === selectedDate.getDay())
  if (!businessHours || businessHours.closed || !employee.workDays.includes(selectedDate.getDay())) return []
  const employeeDay = employee.workSchedule?.find((item) => item.dayOfWeek === selectedDate.getDay()) || { enabled: employee.workDays.includes(selectedDate.getDay()), start: employee.workStart, end: employee.workEnd }; if (!employeeDay.enabled || !employeeDay.start || !employeeDay.end) return []
  const open = Math.max(minutesFromTime(businessHours.open), minutesFromTime(employeeDay.start)); const close = Math.min(minutesFromTime(businessHours.close), minutesFromTime(employeeDay.end)); const today = new Date(); const isToday = toDateKey(today) === date
  const occupied = data.appointments.filter((item) => item.id !== excludeAppointmentId && item.employeeId === employeeId && ACTIVE_STATUSES.includes(item.status) && toDateKey(item.start) === date)
  const unavailable = data.breaks.filter((item) => item.employeeId === employeeId && item.dayOfWeek === selectedDate.getDay())
  const blocks = data.availabilityBlocks.filter((item) => item.employeeId === employeeId)
  const slots = []
  for (let start = open; start + service.durationMinutes <= close; start += 30) {
    const time = `${String(Math.floor(start / 60)).padStart(2, '0')}:${String(start % 60).padStart(2, '0')}`; const end = `${String(Math.floor((start + service.durationMinutes) / 60)).padStart(2, '0')}:${String((start + service.durationMinutes) % 60).padStart(2, '0')}`; const slotStart = combineDateAndTime(selectedDate, time); const slotEnd = combineDateAndTime(selectedDate, end)
    const valid = (!isToday || slotStart >= today) && !occupied.some((item) => { const itemStart = new Date(item.start); const itemEnd = new Date(itemStart.getTime() + (item.serviceDurationMinutes ?? data.services.find((s) => s.id === item.serviceId)?.durationMinutes ?? 30) * 60000); return slotStart < itemEnd && slotEnd > itemStart }) && !unavailable.some((item) => overlaps(time, end, item.start, item.end)) && !blocks.some((item) => item.startAt && item.endAt ? slotStart < new Date(item.endAt) && slotEnd > new Date(item.startAt) : item.date === date && overlaps(time, end, item.start, item.end))
    if (valid) slots.push({ time, endTime: end })
  }
  return slots
}

export const getRecommendedSlots = (options) => getAvailableSlots(options).slice(0, 3)

export const createClient = createStoredClient

export const createAppointment = ({ clientId, employeeId, serviceId, date, time, notes = '', businessId = demoBusiness.id }) => {
  const data = getBusinessStore(businessId); if (!data?.clients.some((item) => item.id === clientId)) throw new Error('Selecciona un cliente válido del negocio.')
  const slot = getAvailableSlots({ date, employeeId, serviceId, businessId }).find((item) => item.time === time); if (!slot) throw new Error('El horario seleccionado ya no está disponible.')
  const service = data.services.find((item) => item.id === serviceId)
  const appointment = { id: uid('appointment'), businessId, clientId, employeeId, serviceId, serviceDurationMinutes: service.durationMinutes, servicePrice: service.price, start: combineDateAndTime(new Date(`${date}T00:00:00`), time).toISOString(), status: 'PENDIENTE', notes: notes.trim(), history: [{ id: uid('history'), action: 'Cita registrada', at: new Date().toISOString() }] }
  updateBusinessStore(businessId, (current) => ({ ...current, appointments: [...current.appointments, appointment] })); return getAppointmentById(appointment.id, businessId)
}

export const updateAppointmentStatus = ({ id, nextStatus, reason = '', businessId = demoBusiness.id }) => {
  const data = getBusinessStore(businessId); const appointment = data?.appointments.find((item) => item.id === id); if (!appointment || !allowedTransitions[appointment.status]?.includes(nextStatus)) throw new Error('La transición de estado no está permitida.')
  if (nextStatus === 'CANCELADA' && new Date(appointment.start).getTime() - Date.now() < 2 * 60 * 60 * 1000) throw new Error('La cancelación requiere al menos dos horas de anticipación.')
  updateBusinessStore(businessId, (current) => ({ ...current, appointments: current.appointments.map((item) => item.id === id ? { ...item, status: nextStatus, history: [...(item.history || []), { id: uid('history'), action: reason || `Estado actualizado a ${nextStatus}`, at: new Date().toISOString() }] } : item) })); return getAppointmentById(id, businessId)
}

export const rescheduleAppointment = ({ id, date, time, employeeId, businessId = demoBusiness.id }) => {
  const data = getBusinessStore(businessId); const appointment = data?.appointments.find((item) => item.id === id); if (!appointment || !['PENDIENTE', 'CONFIRMADA'].includes(appointment.status)) throw new Error('Solo se pueden reprogramar citas pendientes o confirmadas.')
  const nextEmployeeId = employeeId || appointment.employeeId; const slot = getAvailableSlots({ date, time, employeeId: nextEmployeeId, serviceId: appointment.serviceId, excludeAppointmentId: id, businessId }).find((item) => item.time === time); if (!slot) throw new Error('El nuevo horario no está disponible.')
  updateBusinessStore(businessId, (current) => ({ ...current, appointments: current.appointments.map((item) => item.id === id ? { ...item, employeeId: nextEmployeeId, start: combineDateAndTime(new Date(`${date}T00:00:00`), time).toISOString(), history: [...(item.history || []), { id: uid('history'), action: 'Cita reprogramada', at: new Date().toISOString() }] } : item) })); return getAppointmentById(id, businessId)
}
