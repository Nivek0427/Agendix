import { demoAppointments, demoAvailabilityBlocks, demoBreaks, demoBusinessHours, demoClients, demoEmployees, demoServices } from '../mocks/agendixData'
import { addDays, minutesFromTime, toDateKey } from '../utils/dateUtils'

const enrichAppointment = (appointment) => ({
  ...appointment,
  client: demoClients.find((item) => item.id === appointment.clientId),
  employee: demoEmployees.find((item) => item.id === appointment.employeeId),
  service: demoServices.find((item) => item.id === appointment.serviceId),
})

export const getAppointments = ({ startDate, endDate, employeeId = 'all', status = 'all' } = {}) => {
  const start = startDate ? new Date(startDate) : new Date('2000-01-01')
  const end = endDate ? new Date(endDate) : new Date('2100-01-01')
  end.setHours(23, 59, 59, 999)
  return demoAppointments
    .filter((appointment) => {
      const date = new Date(appointment.start)
      return date >= start && date <= end
        && (employeeId === 'all' || appointment.employeeId === employeeId)
        && (status === 'all' || appointment.status === status)
    })
    .map(enrichAppointment)
    .sort((a, b) => new Date(a.start) - new Date(b.start))
}

export const getAppointmentById = (id) => {
  const appointment = demoAppointments.find((item) => item.id === id)
  return appointment ? enrichAppointment(appointment) : null
}

export const getAvailabilityForWeek = ({ weekStart, employeeId = 'all' }) => {
  const days = Array.from({ length: 7 }, (_, index) => addDays(weekStart, index))
  const blocks = demoAvailabilityBlocks.filter((block) => employeeId === 'all' || block.employeeId === employeeId)
  return { businessHours: demoBusinessHours, breaks: demoBreaks, blocks, days }
}

export const getAvailabilityItems = ({ date, time, employeeId = 'all' }) => {
  const dayOfWeek = new Date(date).getDay()
  const dateKey = toDateKey(date)
  const timeStart = minutesFromTime(time)
  const timeEnd = timeStart + 60
  const overlaps = (start, end) => minutesFromTime(start) < timeEnd && minutesFromTime(end) > timeStart
  const breaks = demoBreaks.filter((item) => (item.dayOfWeek === null || item.dayOfWeek === dayOfWeek) && overlaps(item.start, item.end))
  const blocks = demoAvailabilityBlocks.filter((item) => item.date === dateKey && (employeeId === 'all' || item.employeeId === employeeId) && overlaps(item.start, item.end))
  return [...breaks, ...blocks]
}

export const getActiveOccupancy = (appointments) => appointments.filter((item) => item.status !== 'CANCELADA')
