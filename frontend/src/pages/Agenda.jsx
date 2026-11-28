import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import Icon from '../components/common/Icon'
import AgendaToolbar from '../components/agenda/AgendaToolbar'
import AgendaLegend from '../components/agenda/AgendaLegend'
import WeekCalendar from '../components/agenda/WeekCalendar'
import { getAppointments } from '../services/citaService'
import { getEmployees } from '../services/empleadoService'
import { addDays, startOfWeek } from '../utils/dateUtils'

export default function Agenda() {
  const [weekStart, setWeekStart] = useState(startOfWeek(new Date()))
  const [employeeId, setEmployeeId] = useState('all')
  const [status, setStatus] = useState('all')
  const [appointments, setAppointments] = useState([])
  const employees = getEmployees()
  useEffect(() => { setAppointments(getAppointments({ startDate: weekStart, endDate: addDays(weekStart, 6), employeeId, status })) }, [weekStart, employeeId, status])
  return <><section className="page-header"><div><p className="eyebrow">Gestión de agenda</p><h1>Agenda</h1><p className="page-subtitle">Consulta y organiza las citas de tu negocio.</p></div><Link className="button button-primary" to="/citas/nueva"><Icon name="plus" size={17} />Nueva cita</Link></section><section className="card agenda-card"><AgendaToolbar weekStart={weekStart} onPrevious={() => setWeekStart((value) => addDays(value, -7))} onNext={() => setWeekStart((value) => addDays(value, 7))} onToday={() => setWeekStart(startOfWeek(new Date()))} employees={employees} employeeId={employeeId} onEmployeeChange={setEmployeeId} status={status} onStatusChange={setStatus} /><WeekCalendar weekStart={weekStart} appointments={appointments} employeeId={employeeId} /><AgendaLegend /></section></>
}
