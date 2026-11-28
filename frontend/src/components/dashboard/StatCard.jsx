import Icon from '../common/Icon'

const icons = { scheduled: 'calendar', confirmed: 'calendar', pending: 'clock', cancelled: 'calendar' }

export default function StatCard({ label, value, type }) {
  return <article className={`stat-card ${type}`}>
    <div className="stat-icon"><Icon name={icons[type]} size={20} /></div>
    <div><span className="stat-label">{label}</span><strong className="stat-value">{value}</strong></div>
  </article>
}
