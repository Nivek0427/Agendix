import { Link } from 'react-router-dom'
import { useEffect, useState } from 'react'
import Icon from '../components/common/Icon'
import StatCard from '../components/dashboard/StatCard'
import UpcomingAppointments from '../components/dashboard/UpcomingAppointments'
import MiniCalendar from '../components/dashboard/MiniCalendar'
import AvailabilitySummary from '../components/dashboard/AvailabilitySummary'
import { useAuth } from '../context/AuthContext'
import { getDashboardData } from '../services/dashboardService'
import { getEmployees } from '../services/empleadoService'
import { formatLongDate } from '../utils/dateUtils'

export default function Dashboard() {
  const { user } = useAuth()
  const [data, setData] = useState(null)
  const [employees, setEmployees] = useState([])
  const today = new Date()
  useEffect(() => { setData(getDashboardData(today)); setEmployees(getEmployees()) }, [])
  if (!data) return <div className="route-loading">Cargando dashboard…</div>
  const firstName = user?.name?.split(' ')[0] || 'equipo'
  return <><section className="page-header"><div><p className="eyebrow">{formatLongDate(today)}</p><h1>Buenos días, {firstName}</h1><p className="page-subtitle">Aquí tienes un resumen de la actividad de tu negocio.</p></div><div className="page-actions"><Link className="button button-secondary" to="/agenda"><Icon name="calendar" size={17} />Ver agenda</Link><Link className="button button-primary" to="/citas/nueva"><Icon name="plus" size={17} />Nueva cita</Link></div></section><section className="stats-grid"><StatCard label="Citas programadas" value={data.stats.scheduled} type="scheduled" /><StatCard label="Confirmadas" value={data.stats.confirmed} type="confirmed" /><StatCard label="Pendientes" value={data.stats.pending} type="pending" /><StatCard label="Canceladas" value={data.stats.cancelled} type="cancelled" /></section><section className="dashboard-grid"><UpcomingAppointments appointments={data.upcomingAppointments} /><aside className="dashboard-aside"><MiniCalendar date={today} appointments={data.allAppointments} /><AvailabilitySummary activeCount={data.allAppointments.filter((item) => item.status !== 'CANCELADA')} totalEmployees={employees.length} /></aside></section></>
}
