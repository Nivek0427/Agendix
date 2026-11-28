import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Icon } from '../components/common/Icon'

const navigation = [
  { id: 'dashboard', to: '/dashboard', label: 'Panel principal', icon: 'dashboard' },
  { id: 'agenda', to: '/agenda', label: 'Agenda', icon: 'calendar' },
  { id: 'new-appointment', to: '/citas/nueva', label: 'Nueva cita', icon: 'plus' },
  { id: 'clients', to: '/clientes', label: 'Clientes', icon: 'users' },
  { id: 'services', to: '/servicios', label: 'Servicios', icon: 'briefcase', roles: ['ADMINISTRADOR'] },
  { id: 'employees', to: '/empleados', label: 'Empleados', icon: 'user', roles: ['ADMINISTRADOR'] },
  { id: 'schedules', to: '/horarios', label: 'Horarios', icon: 'clock', roles: ['ADMINISTRADOR'] },
]

export function Sidebar({ isOpen, onNavigate }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const visibleItems = navigation.filter(
    (item) => !item.roles || item.roles.includes(user?.role),
  )

  function handleLogout(event) {
    event.preventDefault()
    logout()
    onNavigate()
    navigate('/login', { replace: true })
  }

  return (
    <aside className={`sidebar${isOpen ? ' open' : ''}`} aria-label="Navegación principal">
      <button className="sidebar-close icon-button" type="button" aria-label="Cerrar menú" onClick={onNavigate}><Icon name="close" /></button>
      <NavLink className="brand" to="/dashboard" onClick={onNavigate}>
        <span className="brand-mark">A</span>
        <span>Agendix</span>
      </NavLink>

      <div className="workspace-chip">
        <span className="avatar">{user?.businessCode ?? 'D21'}</span>
        <div>
          <b>{user?.business ?? 'Barbería Distrito 21'}</b>
          <span>Espacio administrativo</span>
        </div>
      </div>

      <span className="nav-label">MENÚ PRINCIPAL</span>
      <nav className="nav">
        {visibleItems.map((item) => (
          <NavLink
            key={item.id}
            to={item.to}
            onClick={onNavigate}
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            <Icon name={item.icon} />
            <span>{item.label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="nav-spacer" />
      <nav className="nav logout">
        <a className="nav-link" href="/logout" onClick={handleLogout}>
          <Icon name="logout" />
          <span>Cerrar sesión</span>
        </a>
      </nav>
    </aside>
  )
}
