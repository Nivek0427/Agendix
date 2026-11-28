import { useEffect, useMemo, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import ClientSelector from '../components/citas/ClientSelector'
import ServiceEmployeeFields from '../components/citas/ServiceEmployeeFields'
import SlotPicker from '../components/citas/SlotPicker'
import AppointmentSummary from '../components/citas/AppointmentSummary'
import { createAppointment, getAvailableSlots, getEmployees, getRecommendedSlots, getServices } from '../services/citaService'
import { createClient, getClients } from '../services/clienteService'
import { addDays, formatLongDate, toDateKey } from '../utils/dateUtils'

export default function NuevaCita() {
  const navigate = useNavigate(); const services = getServices(); const employees = getEmployees(); const clients = getClients()
  const [clientId, setClientId] = useState(''); const [query, setQuery] = useState(''); const [newClient, setNewClient] = useState(false); const [newClientData, setNewClientData] = useState({ name: '', phone: '', email: '' })
  const [serviceId, setServiceId] = useState(services[0]?.id || ''); const [employeeId, setEmployeeId] = useState(''); const [date, setDate] = useState(toDateKey(addDays(new Date(), 1))); const [time, setTime] = useState(''); const [notes, setNotes] = useState(''); const [error, setError] = useState(''); const [success, setSuccess] = useState(''); const [submitting, setSubmitting] = useState(false)
  const eligibleEmployees = employees.filter((employee) => employee.serviceIds.includes(serviceId)); const selectedService = services.find((service) => service.id === serviceId); const selectedEmployee = employees.find((employee) => employee.id === employeeId); const selectedClient = newClient ? newClientData : clients.find((client) => client.id === clientId)
  const slots = useMemo(() => employeeId && serviceId && date ? getAvailableSlots({ date, employeeId, serviceId }) : [], [date, employeeId, serviceId])
  const recommendations = useMemo(() => employeeId && serviceId && date ? getRecommendedSlots({ date, employeeId, serviceId }).map((slot) => ({ ...slot, employeeName: selectedEmployee?.name })) : [], [date, employeeId, serviceId, selectedEmployee?.name])

  useEffect(() => { if (!eligibleEmployees.some((employee) => employee.id === employeeId)) setEmployeeId(eligibleEmployees[0]?.id || '') }, [serviceId])
  useEffect(() => { if (!slots.some((slot) => slot.time === time)) setTime('') }, [slots, time])
  const selectClient = (client) => { setClientId(client.id); setQuery(`${client.name} — ${client.phone}`) }
  const save = () => {
    setError(''); setSuccess(''); setSubmitting(true)
    try {
      if (!serviceId || !employeeId || !date || !time || (!clientId && !newClient)) throw new Error('Completa todos los campos obligatorios.')
      const savedClient = newClient ? createClient({ ...newClientData }) : { id: clientId }
      const appointment = createAppointment({ clientId: savedClient.id, employeeId, serviceId, date, time, notes })
      setSuccess('Cita registrada correctamente.'); navigate(`/citas/${appointment.id}`)
    } catch (caught) { setError(caught.message) } finally { setSubmitting(false) }
  }
  return <><div className="breadcrumb"><Link to="/dashboard">Panel principal</Link><span>›</span><Link to="/agenda">Agenda</Link><span>›</span><b>Nueva cita</b></div><section className="page-header"><div><h1>Registrar nueva cita</h1><p>Completa los datos solicitados para agendar manualmente una cita.</p></div></section>{error && <div className="alert error" role="alert"><b>No se pudo registrar la cita.</b><span>{error}</span></div>}{success && <div className="alert success" role="status">{success}</div>}<div className="form-layout"><div><ClientSelector clients={clients} clientId={clientId} query={query} onQueryChange={setQuery} onSelect={selectClient} newClient={newClient} onNewClientChange={setNewClient} newClientData={newClientData} onNewClientDataChange={setNewClientData} /><ServiceEmployeeFields services={services} employees={employees} serviceId={serviceId} employeeId={employeeId} onServiceChange={setServiceId} onEmployeeChange={setEmployeeId} /><SlotPicker date={date} onDateChange={setDate} slots={slots} selectedTime={time} onTimeChange={setTime} notes={notes} onNotesChange={setNotes} /></div><AppointmentSummary client={selectedClient} service={selectedService} employee={selectedEmployee} date={date ? formatLongDate(new Date(`${date}T00:00:00`)) : ''} time={time} recommendations={recommendations.map((option) => ({ ...option, onSelect: () => setTime(option.time) }))} onSubmit={save} submitting={submitting} /></div></>
}
