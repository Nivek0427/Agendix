import { demoBusiness } from '../mocks/agendixData'
import { getBusinessStore, updateBusinessStore } from './storageService'

const uid = () => `service-${crypto?.randomUUID?.() || `${Date.now()}-${Math.random().toString(16).slice(2)}`}`
const assertAdmin = (role) => { if (role !== 'ADMINISTRADOR') throw new Error('Solo un administrador puede gestionar servicios.') }

export const getServices = (businessId = demoBusiness.id) => getBusinessStore(businessId)?.services || []
export const getServiceById = (id, businessId = demoBusiness.id) => getServices(businessId).find((service) => service.id === id) || null
export const validateService = ({ name, durationMinutes, price, active = true }) => {
  const errors = {}
  if (!name?.trim()) errors.name = 'El nombre del servicio es obligatorio.'
  if (!Number.isInteger(Number(durationMinutes)) || Number(durationMinutes) <= 0) errors.durationMinutes = 'La duración debe ser un número entero mayor que cero.'
  if (price === '' || price == null || Number.isNaN(Number(price)) || Number(price) < 0) errors.price = 'El precio debe ser un valor mayor o igual a cero.'
  if (typeof active !== 'boolean') errors.active = 'El estado del servicio no es válido.'
  return errors
}
export const createService = ({ businessId = demoBusiness.id, role, ...form }) => { assertAdmin(role); const errors = validateService(form); if (Object.keys(errors).length) throw Object.assign(new Error('Revisa los datos del servicio.'), { errors }); const service = { id: uid(), businessId, name: form.name.trim(), description: form.description?.trim() || '', durationMinutes: Number(form.durationMinutes), price: Number(form.price), active: form.active !== false, createdAt: new Date().toISOString(), updatedAt: new Date().toISOString() }; updateBusinessStore(businessId, (data) => ({ ...data, services: [...data.services, service] })); return service }
export const updateService = ({ id, businessId = demoBusiness.id, role, ...form }) => { assertAdmin(role); const errors = validateService(form); if (Object.keys(errors).length) throw Object.assign(new Error('Revisa los datos del servicio.'), { errors }); let result; updateBusinessStore(businessId, (data) => ({ ...data, services: data.services.map((item) => item.id === id ? (result = { ...item, name: form.name.trim(), description: form.description?.trim() || '', durationMinutes: Number(form.durationMinutes), price: Number(form.price), active: form.active !== false, updatedAt: new Date().toISOString() }) : item) })); if (!result) throw new Error('El servicio no pertenece al negocio.'); return result }
export const getFutureAppointmentsForService = (id, businessId = demoBusiness.id) => getBusinessStore(businessId)?.appointments.filter((item) => item.serviceId === id && ['PENDIENTE', 'CONFIRMADA'].includes(item.status) && new Date(item.start) >= new Date()) || []
export const setServiceActive = ({ id, active, businessId = demoBusiness.id, role }) => { assertAdmin(role); let result; updateBusinessStore(businessId, (data) => ({ ...data, services: data.services.map((item) => item.id === id ? (result = { ...item, active: Boolean(active), updatedAt: new Date().toISOString() }) : item) })); if (!result) throw new Error('El servicio no pertenece al negocio.'); return result }
