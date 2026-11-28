import { Link } from 'react-router-dom'
import Icon from '../common/Icon'
import { addDays, formatTime, minutesFromTime, toDateKey } from '../../utils/dateUtils'
import { getAvailabilityItems } from '../../services/citaService'

const hours = Array.from({ length: 9 }, (_, index) => `${String(index + 9).padStart(2, '0')}:00`)
const statusClass = { CONFIRMADA: 'confirmed', PENDIENTE: 'pending', COMPLETADA: 'completed', CANCELADA: 'cancelled' }

export default function WeekCalendar({ weekStart, appointments, employeeId }) {
  const days = Array.from({ length: 7 }, (_, index) => addDays(weekStart, index))
  const todayKey = toDateKey(new Date())
  return <div className="week-calendar-wrap"><div className="week-calendar"><div className="week-corner" />{days.map((day) => <div className={`week-day-header ${toDateKey(day) === todayKey ? 'current-day' : ''}`} key={toDateKey(day)}><span>{new Intl.DateTimeFormat('es-CO', { weekday: 'short' }).format(day)}</span><strong>{day.getDate()}</strong></div>)}{hours.map((hour) => <div className="calendar-row" key={hour}><div className="time-label">{formatTime(new Date(`2020-01-01T${hour}:00`))}</div>{days.map((day) => { const dateKey = toDateKey(day); const items = appointments.filter((item) => toDateKey(item.start) === dateKey && new Date(item.start).getHours() === Number(hour.slice(0, 2))); const availability = getAvailabilityItems({ date: day, time: hour, employeeId }); return <div className="calendar-cell" key={`${dateKey}-${hour}`}>{availability.map((item) => <div className="availability-block" key={item.id}><Icon name="clock" size={12} />{item.label}</div>)}{items.map((item) => <Link className={`cal-event ${statusClass[item.status]}`} style={{ minHeight: `${Math.max(48, (item.service?.durationMinutes || 30) * 1.05)}px` }} to={`/citas/${item.id}`} key={item.id}><strong>{formatTime(item.start)} · {item.client?.name}</strong><span>{item.service?.name}</span><small>{item.employee?.name}</small></Link>)}</div> })}</div>)}</div></div>
}
