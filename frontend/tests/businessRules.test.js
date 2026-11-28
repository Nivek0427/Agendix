import test, { beforeEach, mock } from 'node:test'
import assert from 'node:assert/strict'

const fixedNow = new Date('2026-11-27T12:00:00')
mock.timers.enable({ apis: ['Date'], now: fixedNow })

const memory = new Map()
const storage = { getItem: (key) => memory.get(key) || null, setItem: (key, value) => memory.set(key, value), removeItem: (key) => memory.delete(key) }
globalThis.window = { localStorage: storage }
globalThis.localStorage = storage
globalThis.sessionStorage = { getItem: (key) => memory.get(`session:${key}`) || null, setItem: (key, value) => memory.set(`session:${key}`, value), removeItem: (key) => memory.delete(`session:${key}`) }

let auth; let clients; let services; let employees; let schedules; let appointments; let storageService; let businessId
beforeEach(async () => {
  memory.clear()
  auth = await import('../src/services/authService.js')
  clients = await import('../src/services/clienteService.js')
  services = await import('../src/services/servicioService.js')
  employees = await import('../src/services/empleadoService.js')
  schedules = await import('../src/services/horarioService.js')
  appointments = await import('../src/services/citaService.js')
  storageService = await import('../src/services/storageService.js')
  businessId = 'business-d21'
})

const monday = '2026-12-14'
const tuesday = '2026-12-15'
const assertMessage = (callback, pattern) => assert.throws(callback, pattern)
const configureMonday = (employeeId) => {
  const schedule = schedules.getEmployeeSchedule(employeeId, businessId).map((day) => day.dayOfWeek === 1 ? { ...day, enabled: true, start: '09:00', end: '18:00' } : day)
  schedules.updateEmployeeSchedule({ businessId, role: 'ADMINISTRADOR', employeeId, schedule })
}

test('autentica credenciales válidas y rechaza credenciales inválidas', () => {
  assert.equal(auth.authenticateMockUser('ADMIN@AGENDIX.LOCAL', 'Admin123!').role, 'ADMINISTRADOR')
  assertMessage(() => auth.authenticateMockUser('admin@agendix.local', 'incorrecta'), /Correo electrónico o contraseña incorrectos/)
})

test('guarda y elimina la sesión simulada', () => {
  const user = auth.authenticateMockUser('empleado@agendix.local', 'Empleado123!')
  auth.saveMockSession(user, true)
  assert.equal(auth.getMockSession().role, 'EMPLEADO')
  auth.clearMockSession()
  assert.equal(auth.getMockSession(), null)
})

test('rechaza operaciones administrativas para un empleado', () => {
  assertMessage(() => services.createService({ businessId, role: 'EMPLEADO', name: 'No permitido', durationMinutes: 30, price: 0 }), /Solo un administrador/)
  assertMessage(() => employees.createEmployee({ businessId, role: 'EMPLEADO', name: 'No permitido', serviceIds: [] }), /Solo un administrador/)
  assertMessage(() => schedules.updateBusinessHours({ businessId, role: 'EMPLEADO', hours: schedules.getBusinessHours(businessId) }), /Solo un administrador/)
})

test('valida servicios y acepta precio igual a cero', () => {
  assertMessage(() => services.createService({ businessId, role: 'ADMINISTRADOR', name: '', durationMinutes: 30, price: 0 }), /Revisa los datos del servicio/)
  assertMessage(() => services.createService({ businessId, role: 'ADMINISTRADOR', name: 'Servicio inválido', durationMinutes: 0, price: -1 }), /Revisa los datos del servicio/)
  const service = services.createService({ businessId, role: 'ADMINISTRADOR', name: 'Consulta gratuita', durationMinutes: 30, price: 0 })
  assert.equal(service.price, 0)
})

test('crea empleados con asignaciones únicas y permite actualizar sus datos', () => {
  const employee = employees.createEmployee({ businessId, role: 'ADMINISTRADOR', name: 'Empleado de prueba', phone: '300 123 4567', serviceIds: ['service-corte', 'service-corte'] })
  assert.deepEqual(employee.serviceIds, ['service-corte'])
  const updated = employees.updateEmployee({ businessId, role: 'ADMINISTRADOR', id: employee.id, name: 'Empleado actualizado', phone: '300 765 4321', serviceIds: ['service-corte', 'service-barba'] })
  assert.equal(updated.name, 'Empleado actualizado')
  assert.deepEqual(updated.serviceIds, ['service-corte', 'service-barba'])
})

test('excluye servicios y empleados inactivos de nuevas citas', () => {
  services.setServiceActive({ businessId, role: 'ADMINISTRADOR', id: 'service-corte', active: false })
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' }), /horario seleccionado ya no está disponible/)
  services.setServiceActive({ businessId, role: 'ADMINISTRADOR', id: 'service-corte', active: true })
  employees.setEmployeeActive({ businessId, role: 'ADMINISTRADOR', id: 'employee-andres', active: false })
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' }), /horario seleccionado ya no está disponible/)
  employees.setEmployeeActive({ businessId, role: 'ADMINISTRADOR', id: 'employee-andres', active: true })
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-color', date: monday, time: '10:00' }), /horario seleccionado ya no está disponible/)
})

test('registra citas consecutivas sin superposición', () => {
  const first = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  const second = appointments.createAppointment({ businessId, clientId: 'client-mateo', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '11:00' })
  assert.notEqual(first.id, second.id)
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-sofia', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:30' }), /horario seleccionado ya no está disponible/)
})

test('rechaza una duración que excede la jornada disponible', () => {
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-felipe', serviceId: 'service-color', date: monday, time: '17:00' }), /horario seleccionado ya no está disponible/)
})

test('reprograma una cita válida conservando el profesional', () => {
  const original = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  const updated = appointments.rescheduleAppointment({ businessId, id: original.id, date: tuesday, time: '10:00' })
  assert.equal(updated.employeeId, 'employee-andres')
  assert.equal(updated.start.slice(0, 10), tuesday)
  assert.equal(updated.history.length, 2)
})

test('rechaza una reprogramación incompatible y conserva los datos originales', () => {
  const original = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  appointments.createAppointment({ businessId, clientId: 'client-mateo', employeeId: 'employee-andres', serviceId: 'service-corte', date: tuesday, time: '10:00' })
  const before = appointments.getAppointmentById(original.id, businessId)
  assertMessage(() => appointments.rescheduleAppointment({ businessId, id: original.id, date: tuesday, time: '10:00' }), /nuevo horario no está disponible/)
  const after = appointments.getAppointmentById(original.id, businessId)
  assert.equal(after.start, before.start)
  assert.equal(after.employeeId, before.employeeId)
  assert.equal(after.history.length, before.history.length)
})

test('permite cancelar exactamente dos horas antes y libera el horario', () => {
  const exact = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-camila', serviceId: 'service-corte', date: '2026-11-27', time: '14:00' })
  assert.equal(appointments.getAvailableSlots({ businessId, date: '2026-11-27', employeeId: 'employee-camila', serviceId: 'service-corte' }).some((slot) => slot.time === '14:00'), false)
  const cancelled = appointments.updateAppointmentStatus({ businessId, id: exact.id, nextStatus: 'CANCELADA', now: new Date('2026-11-27T12:00:00') })
  assert.equal(cancelled.status, 'CANCELADA')
  assert.equal(appointments.getAvailableSlots({ businessId, date: '2026-11-27', employeeId: 'employee-camila', serviceId: 'service-corte' }).some((slot) => slot.time === '14:00'), true)
})

test('rechaza cancelaciones con menos de dos horas de anticipación', () => {
  const appointment = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-felipe', serviceId: 'service-corte', date: '2026-11-27', time: '13:30' })
  assertMessage(() => appointments.updateAppointmentStatus({ businessId, id: appointment.id, nextStatus: 'CANCELADA', now: new Date('2026-11-27T12:00:00') }), /al menos dos horas/)
  assert.equal(appointments.getAppointmentById(appointment.id, businessId).status, 'PENDIENTE')
})

test('aplica transiciones válidas, rechaza inválidas y conserva historial', () => {
  const appointment = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  appointments.updateAppointmentStatus({ businessId, id: appointment.id, nextStatus: 'CONFIRMADA' })
  appointments.updateAppointmentStatus({ businessId, id: appointment.id, nextStatus: 'COMPLETADA' })
  const completed = appointments.getAppointmentById(appointment.id, businessId)
  assert.equal(completed.status, 'COMPLETADA')
  assert.equal(completed.history.length, 3)
  assertMessage(() => appointments.updateAppointmentStatus({ businessId, id: appointment.id, nextStatus: 'CANCELADA' }), /transición de estado no está permitida/)
})

test('valida clientes, correo opcional y teléfonos duplicados normalizados', () => {
  assertMessage(() => clients.createClient({ businessId, name: '', phone: '3001234567' }), /nombre completo es obligatorio/)
  assertMessage(() => clients.createClient({ businessId, name: 'Cliente', phone: '' }), /teléfono válido/)
  assertMessage(() => clients.createClient({ businessId, name: 'Cliente', phone: '3001234567', email: 'correo-invalido' }), /correo electrónico no tiene/)
  const client = clients.createClient({ businessId, name: 'Cliente válido', phone: '300 123 4567' })
  assert.equal(client.email, '')
  assertMessage(() => clients.createClient({ businessId, name: 'Duplicado', phone: '+57 300 123 4567' }), /Ya existe un cliente/)
})

test('edita un cliente conservando su historial y separando negocios', () => {
  const client = clients.createClient({ businessId, name: 'Cliente con historial', phone: '301 222 3344', email: 'cliente@example.com' })
  appointments.createAppointment({ businessId, clientId: client.id, employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  const updated = clients.updateClient({ businessId, id: client.id, name: 'Cliente actualizado', phone: '301 222 3344', email: '' })
  assert.equal(updated.name, 'Cliente actualizado')
  assert.equal(clients.getClientHistory(client.id, businessId).length, 1)
  const base = storageService.getBusinessStore(businessId)
  const otherBusinessId = 'business-other'
  const other = JSON.parse(JSON.stringify({ ...base, business: { ...base.business, id: otherBusinessId, name: 'Negocio alterno' }, clients: [], appointments: [] }))
  memory.set(storageService.STORAGE_KEY, JSON.stringify({ businesses: { [businessId]: base, [otherBusinessId]: other } }))
  const otherClient = clients.createClient({ businessId: otherBusinessId, name: 'Mismo teléfono', phone: '301 222 3344' })
  assert.equal(otherClient.businessId, otherBusinessId)
})

test('prioriza recomendaciones que compactan huecos y limita a tres resultados', () => {
  appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-facial', date: monday, time: '10:00' })
  appointments.createAppointment({ businessId, clientId: 'client-mateo', employeeId: 'employee-andres', serviceId: 'service-facial', date: monday, time: '11:30' })
  const recommendations = appointments.getRecommendedSlots({ businessId, date: monday, employeeId: 'employee-andres', serviceId: 'service-facial' })
  assert.ok(recommendations.length <= 3)
  assert.equal(recommendations.some((slot) => slot.time === '10:30'), true)
  assert.equal(recommendations.some((slot) => slot.time === '11:00'), true)
})

test('revalida disponibilidad inmediatamente antes de guardar una cita', () => {
  const available = appointments.getAvailableSlots({ businessId, date: monday, employeeId: 'employee-andres', serviceId: 'service-corte' }).some((slot) => slot.time === '10:00')
  assert.equal(available, true)
  appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  assertMessage(() => appointments.createAppointment({ businessId, clientId: 'client-mateo', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' }), /horario seleccionado ya no está disponible/)
})

test('valida jornadas, días cerrados y conflictos con citas futuras', () => {
  assert.deepEqual(schedules.validateBusinessHours(schedules.getBusinessHours(businessId).map((day) => day.dayOfWeek === 1 ? { ...day, open: '18:00', close: '09:00' } : day))[1], 'La apertura debe ser anterior al cierre.')
  const closed = schedules.getBusinessHours(businessId).map((day) => day.dayOfWeek === 0 ? { ...day, closed: true } : day)
  assert.deepEqual(schedules.validateBusinessHours(closed), {})
  const employee = employees.createEmployee({ businessId, role: 'ADMINISTRADOR', name: 'Empleado jornada', serviceIds: ['service-corte'] })
  configureMonday(employee.id)
  appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: employee.id, serviceId: 'service-corte', date: monday, time: '10:00' })
  const reduced = schedules.getEmployeeSchedule(employee.id, businessId).map((day) => day.dayOfWeek === 1 ? { ...day, start: '11:00' } : day)
  assertMessage(() => schedules.updateEmployeeSchedule({ businessId, role: 'ADMINISTRADOR', employeeId: employee.id, schedule: reduced }), /deja citas/) 
})

test('rechaza descansos incompatibles y bloqueos superpuestos a citas', () => {
  const employee = employees.createEmployee({ businessId, role: 'ADMINISTRADOR', name: 'Empleado disponibilidad', serviceIds: ['service-corte'] })
  configureMonday(employee.id)
  assertMessage(() => schedules.addBreak({ businessId, role: 'ADMINISTRADOR', employeeId: employee.id, dayOfWeek: 1, start: '18:00', end: '19:00' }), /dentro de una jornada/)
  schedules.addBreak({ businessId, role: 'ADMINISTRADOR', employeeId: employee.id, dayOfWeek: 1, start: '12:00', end: '13:00' })
  assertMessage(() => schedules.addBreak({ businessId, role: 'ADMINISTRADOR', employeeId: employee.id, dayOfWeek: 1, start: '12:30', end: '13:30' }), /superpone/)
  appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: employee.id, serviceId: 'service-corte', date: monday, time: '14:00' })
  assertMessage(() => schedules.addBlock({ businessId, role: 'ADMINISTRADOR', employeeId: employee.id, date: monday, start: '14:30', end: '15:30', reason: 'Permiso' }), /coincide con una cita/)
})

test('soporta bloqueos multijornada y los limita al profesional correspondiente', () => {
  const block = schedules.addBlock({ businessId, role: 'ADMINISTRADOR', employeeId: 'employee-andres', date: monday, start: '15:00', end: '11:00', startAt: '2026-12-14T20:00:00.000Z', endAt: '2026-12-16T16:00:00.000Z', reason: 'Ausencia extendida' })
  assert.equal(appointments.getAvailabilityItems({ businessId, employeeId: 'employee-andres', date: tuesday, time: '10:00' }).some((item) => item.id === block.id), true)
  assert.equal(appointments.getAvailabilityItems({ businessId, employeeId: 'employee-felipe', date: tuesday, time: '10:00' }).some((item) => item.id === block.id), false)
})

test('conserva snapshots históricos de duración y precio', () => {
  const appointment = appointments.createAppointment({ businessId, clientId: 'client-laura', employeeId: 'employee-andres', serviceId: 'service-corte', date: monday, time: '10:00' })
  services.updateService({ businessId, role: 'ADMINISTRADOR', id: 'service-corte', name: 'Corte actualizado', description: 'Nuevo', durationMinutes: 90, price: 99900, active: true })
  const stored = appointments.getAppointmentById(appointment.id, businessId)
  assert.equal(stored.service.durationMinutes, 45)
  assert.equal(stored.service.price, 28000)
})
