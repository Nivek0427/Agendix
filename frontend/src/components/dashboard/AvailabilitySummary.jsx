import Icon from '../common/Icon'

export default function AvailabilitySummary({ activeCount, totalEmployees }) {
  const available = Math.max(totalEmployees - new Set(activeCount.map((item) => item.employeeId)).size, 0)
  return <section className="card availability-card"><div className="card-header"><h2>Disponibilidad</h2><Icon name="clock" size={18} /></div><div className="availability-row"><span><i className="dot dot-green" />Disponibles</span><strong>{available}</strong></div><div className="availability-row"><span><i className="dot dot-blue" />Con citas</span><strong>{totalEmployees - available}</strong></div><p className="card-note">Basado en las citas activas de hoy.</p></section>
}
