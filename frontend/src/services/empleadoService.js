import { demoEmployees } from '../mocks/agendixData'

export const getEmployees = () => demoEmployees.filter((employee) => employee.active)

export const getEmployeeById = (id) => demoEmployees.find((employee) => employee.id === id) || null
