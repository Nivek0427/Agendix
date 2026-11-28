import { Navigate, Route, Routes } from 'react-router-dom'
import { ProtectedRoute } from '../components/auth/ProtectedRoute'
import { AppLayout } from '../layout/AppLayout'
import { Login } from '../pages/Login'
import { RoutePlaceholder } from '../pages/RoutePlaceholder'
import Dashboard from '../pages/Dashboard'
import Agenda from '../pages/Agenda'
import NuevaCita from '../pages/NuevaCita'
import DetalleCita from '../pages/DetalleCita'
import ReprogramarCita from '../pages/ReprogramarCita'
import Clientes from '../pages/Clientes'
import Servicios from '../pages/Servicios'
import Empleados from '../pages/Empleados'
import Horarios from '../pages/Horarios'

const pages = {
  dashboard: {
    title: 'Panel principal',
    description: 'Consulta rápidamente la actividad y las próximas citas de tu negocio.',
  },
  agenda: {
    title: 'Agenda de citas',
    description: 'Visualiza la programación del negocio organizada por fechas y horarios.',
  },
  newAppointment: {
    title: 'Registrar nueva cita',
    description: 'El formulario para registrar manualmente una solicitud estará disponible aquí.',
  },
  appointmentDetail: {
    title: 'Detalle de la cita',
    description: 'Consulta la información y el estado de una cita registrada.',
  },
  reschedule: {
    title: 'Reprogramar cita',
    description: 'Selecciona una nueva fecha y hora cuando este módulo esté habilitado.',
  },
  clients: {
    title: 'Gestión de clientes',
    description: 'Administra los datos de contacto e historial de clientes del negocio.',
  },
  services: {
    title: 'Servicios',
    description: 'Configura el catálogo de servicios ofrecidos por el establecimiento.',
  },
  employees: {
    title: 'Empleados',
    description: 'Administra el personal autorizado y sus servicios asignados.',
  },
  schedules: {
    title: 'Horarios y disponibilidad',
    description: 'Configura jornadas, descansos y bloqueos de disponibilidad.',
  },
}

function Page({ page }) {
  return <RoutePlaceholder {...pages[page]} />
}

export function AppRoutes() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<AppLayout />}>
          <Route path="/dashboard" element={<Dashboard />} />
          <Route path="/agenda" element={<Agenda />} />
          <Route path="/citas/nueva" element={<NuevaCita />} />
          <Route path="/citas/:id/reprogramar" element={<ReprogramarCita />} />
          <Route path="/citas/:id" element={<DetalleCita />} />
          <Route path="/clientes" element={<Clientes />} />
          <Route element={<ProtectedRoute allowedRoles={['ADMINISTRADOR']} />}>
            <Route path="/servicios" element={<Servicios />} />
            <Route path="/empleados" element={<Empleados />} />
            <Route path="/horarios" element={<Horarios />} />
          </Route>
        </Route>
      </Route>
      <Route path="/" element={<Navigate to="/login" replace />} />
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  )
}
