import { addDays, startOfWeek, toDateKey } from '../../utils/dateUtils'

export default function MiniCalendar({ date = new Date(), appointments = [] }) {
  const monthStart = new Date(date.getFullYear(), date.getMonth(), 1)
  const firstCell = startOfWeek(monthStart)
  const todayKey = toDateKey(new Date())
  const appointmentDays = new Set(appointments.map((item) => toDateKey(item.start)))
  const monthName = new Intl.DateTimeFormat('es-CO', { month: 'long', year: 'numeric' }).format(date).replace(/^([a-záéíóúñ]+)/i, (month) => `${month.charAt(0).toUpperCase()}${month.slice(1)}`)
  const days = Array.from({ length: 42 }, (_, index) => addDays(firstCell, index))
  return <section className="card mini-calendar"><div className="card-header"><h2>{monthName}</h2></div><div className="mini-weekdays">{['L', 'M', 'X', 'J', 'V', 'S', 'D'].map((day) => <span key={day}>{day}</span>)}</div><div className="mini-grid">{days.map((day) => { const key = toDateKey(day); const muted = day.getMonth() !== date.getMonth(); return <span key={key} className={`${muted ? 'muted-day' : ''} ${key === todayKey ? 'today' : ''} ${appointmentDays.has(key) ? 'has-event' : ''}`}>{day.getDate()}</span> })}</div></section>
}
