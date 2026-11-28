import { addDays, combineDateAndTime, startOfWeek, toDateKey } from '../utils/dateUtils'

export const demoBusiness = {
  id: 'business-d21',
  name: 'Barbería Distrito 21',
  address: 'Cra. 21 # 84-16, Bogotá',
  phone: '+57 601 555 2142',
}

export const demoServices = [
  { id: 'service-corte', name: 'Corte clásico', description: 'Corte tradicional personalizado según el estilo del cliente.', durationMinutes: 45, price: 28000, active: true },
  { id: 'service-barba', name: 'Corte + barba', description: 'Servicio completo de corte, perfilado y arreglo de barba.', durationMinutes: 60, price: 42000, active: true },
  { id: 'service-facial', name: 'Afeitado facial', description: 'Afeitado y cuidado facial con acabado profesional.', durationMinutes: 30, price: 22000, active: true },
  { id: 'service-color', name: 'Diseño y color', description: 'Diseño de imagen y coloración especializada.', durationMinutes: 90, price: 65000, active: true },
]

export const demoEmployees = [
  { id: 'employee-andres', name: 'Andrés Martínez', initials: 'AM', phone: '301 555 2098', role: 'Barbero', serviceIds: ['service-corte', 'service-barba', 'service-facial'], workDays: [1, 2, 3, 4, 5, 6], workStart: '09:00', workEnd: '18:00', active: true },
  { id: 'employee-felipe', name: 'Felipe Ramírez', initials: 'FR', phone: '315 555 4488', role: 'Barbero', serviceIds: ['service-corte', 'service-barba', 'service-color'], workDays: [1, 2, 3, 4, 5, 6], workStart: '09:00', workEnd: '18:00', active: true },
  { id: 'employee-camila', name: 'Camila Torres', initials: 'CT', phone: '300 555 7120', role: 'Administradora', serviceIds: ['service-corte', 'service-color'], workDays: [1, 2, 3, 4, 5], workStart: '09:00', workEnd: '18:00', active: true },
]

export const demoClients = [
  { id: 'client-laura', name: 'Laura Gómez', phone: '+57 310 456 7281' },
  { id: 'client-mateo', name: 'Mateo Rodríguez', phone: '+57 315 882 1044' },
  { id: 'client-sofia', name: 'Sofía Martínez', phone: '+57 300 741 9630' },
  { id: 'client-diego', name: 'Diego Hernández', phone: '+57 318 229 4471' },
  { id: 'client-valentina', name: 'Valentina Rojas', phone: '+57 311 608 2205' },
  { id: 'client-santiago', name: 'Santiago Pérez', phone: '+57 316 903 1158' },
]

const currentWeek = startOfWeek(new Date())
const appointmentDate = (dayOffset, time) => combineDateAndTime(addDays(currentWeek, dayOffset), time).toISOString()

export const demoAppointments = [
  { id: 'appointment-001', businessId: demoBusiness.id, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-barba', start: appointmentDate(0, '09:30'), status: 'COMPLETADA' },
  { id: 'appointment-002', businessId: demoBusiness.id, clientId: 'client-mateo', employeeId: 'employee-felipe', serviceId: 'service-corte', start: appointmentDate(0, '11:00'), status: 'CONFIRMADA' },
  { id: 'appointment-003', businessId: demoBusiness.id, clientId: 'client-sofia', employeeId: 'employee-camila', serviceId: 'service-facial', start: appointmentDate(0, '15:00'), status: 'PENDIENTE' },
  { id: 'appointment-004', businessId: demoBusiness.id, clientId: 'client-diego', employeeId: 'employee-andres', serviceId: 'service-corte', start: appointmentDate(1, '10:00'), status: 'CONFIRMADA' },
  { id: 'appointment-005', businessId: demoBusiness.id, clientId: 'client-valentina', employeeId: 'employee-felipe', serviceId: 'service-color', start: appointmentDate(2, '14:00'), status: 'PENDIENTE' },
  { id: 'appointment-006', businessId: demoBusiness.id, clientId: 'client-santiago', employeeId: 'employee-andres', serviceId: 'service-barba', start: appointmentDate(3, '16:00'), status: 'CANCELADA' },
  { id: 'appointment-007', businessId: demoBusiness.id, clientId: 'client-laura', employeeId: 'employee-camila', serviceId: 'service-corte', start: appointmentDate(4, '09:00'), status: 'CONFIRMADA' },
  { id: 'appointment-008', businessId: demoBusiness.id, clientId: 'client-mateo', employeeId: 'employee-felipe', serviceId: 'service-barba', start: appointmentDate(5, '12:30'), status: 'PENDIENTE' },
]

export const demoBusinessHours = [
  { dayOfWeek: 1, label: 'Lunes', open: '09:00', close: '18:00', closed: false },
  { dayOfWeek: 2, label: 'Martes', open: '09:00', close: '18:00', closed: false },
  { dayOfWeek: 3, label: 'Miércoles', open: '09:00', close: '18:00', closed: false },
  { dayOfWeek: 4, label: 'Jueves', open: '09:00', close: '18:00', closed: false },
  { dayOfWeek: 5, label: 'Viernes', open: '09:00', close: '18:00', closed: false },
  { dayOfWeek: 6, label: 'Sábado', open: '09:00', close: '16:00', closed: false },
  { dayOfWeek: 0, label: 'Domingo', open: null, close: null, closed: true },
]

export const demoBreaks = [
  { id: 'break-andres', employeeId: 'employee-andres', dayOfWeek: 1, start: '12:00', end: '13:00', label: 'Descanso' },
  { id: 'break-felipe', employeeId: 'employee-felipe', dayOfWeek: 3, start: '12:00', end: '13:00', label: 'Descanso' },
  { id: 'break-camila', employeeId: 'employee-camila', dayOfWeek: 5, start: '12:00', end: '13:00', label: 'Descanso' },
]

export const demoAvailabilityBlocks = [
  { id: 'block-001', employeeId: 'employee-felipe', date: toDateKey(addDays(currentWeek, 2)), start: '16:00', end: '17:00', label: 'Bloqueo' },
  { id: 'block-002', employeeId: 'employee-andres', date: toDateKey(addDays(currentWeek, 4)), start: '13:00', end: '14:00', label: 'Permiso' },
]

export const appointmentStatuses = ['PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA']
