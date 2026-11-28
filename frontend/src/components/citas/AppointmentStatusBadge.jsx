const labels = { PENDIENTE: 'Pendiente', CONFIRMADA: 'Confirmada', CANCELADA: 'Cancelada', COMPLETADA: 'Completada' }

export default function AppointmentStatusBadge({ status }) {
  return <span className={`badge ${status.toLowerCase()}`}>{labels[status] || status}</span>
}
