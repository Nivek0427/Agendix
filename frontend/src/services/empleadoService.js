import { getEmployees as getStoredEmployees } from './citaService'

export const getEmployees = (businessId) => getStoredEmployees(businessId)

export const getEmployeeById = (id, businessId) => getEmployees(businessId).find((employee) => employee.id === id) || null
