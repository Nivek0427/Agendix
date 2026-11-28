import { Link } from 'react-router-dom'
import Icon from '../common/Icon'
import { formatTime, toDateKey } from '../../utils/dateUtils'

const statusLabels = { PENDIENTE: 'Pendiente', CONFIRMADA: 'Confirmada', COMPLETADA: 'Completada', CANCELADA: 'Cancelada' }

export default function UpcomingAppointments({ appointments }) {
  const todayKey = toDateKey(new Date())
  const hasFuture = appointments.some((appointment) => toDateKey(appointment.start) !== todayKey)
  return <section className="card upcoming-card">
    <div className="card-header"><div><h2>Próximas citas</h2><p>{hasFuture ? 'Agenda de hoy y próximos días' : 'Agenda del día'}</p></div><Link className="text-link" to="/agenda">Ver agenda <Icon name="arrowRight" size={15} /></Link></div>
    {appointments.length === 0 ? <div className="empty-state"><Icon name="calendar" size={28} /><p>No hay citas pendientes para hoy.</p></div> : <div className="appointments-table-wrap"><table className="appointments-table"><thead><tr><th>Cliente</th><th>Servicio</th><th>Profesional</th><th>Hora</th><th>Estado</th><th /></tr></thead><tbody>{appointments.map((appointment) => <tr key={appointment.id}>
      <td><div className="client-cell"><span className="avatar avatar-sm">{appointment.client?.name.split(' ').map((part) => part[0]).slice(0, 2).join('')}</span><div><strong>{appointment.client?.name}</strong><small>{appointment.client?.phone}</small></div></div></td>
      <td>{appointment.service?.name}</td><td>{appointment.employee?.name}</td><td><strong>{formatTime(appointment.start)}</strong>{toDateKey(appointment.start) !== todayKey && <small className="appointment-date">{new Intl.DateTimeFormat('es-CO', { day: 'numeric', month: 'short' }).format(new Date(appointment.start))}</small>}</td>
      <td><span className={`badge ${appointment.status.toLowerCase()}`}>{statusLabels[appointment.status]}</span></td>
      <td><Link className="table-action" to={`/citas/${appointment.id}`} aria-label={`Ver cita de ${appointment.client?.name}`}><Icon name="arrowRight" size={16} /></Link></td>
    </tr>)}</tbody></table></div>}
  </section>
}
