import { getActiveOccupancy, getAppointments } from './citaService'
import { addDays, parseDateKey, toDateKey } from '../utils/dateUtils'

export const getDashboardData = (date = new Date()) => {
  const dateKey = toDateKey(date)
  const dayStart = parseDateKey(dateKey)
  const enriched = getAppointments({ startDate: dayStart, endDate: dayStart })
  const active = getActiveOccupancy(enriched)
  const upcoming = getActiveOccupancy(getAppointments({ startDate: dayStart, endDate: addDays(dayStart, 6) }))
  return {
    stats: {
      scheduled: active.length,
      confirmed: enriched.filter((item) => item.status === 'CONFIRMADA').length,
      pending: enriched.filter((item) => item.status === 'PENDIENTE').length,
      cancelled: enriched.filter((item) => item.status === 'CANCELADA').length,
    },
    upcomingAppointments: upcoming.slice(0, 6),
    allAppointments: enriched,
  }
}
