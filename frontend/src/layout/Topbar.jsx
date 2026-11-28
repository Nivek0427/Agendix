import { useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Icon } from '../components/common/Icon'

export function Topbar({ onMenuClick }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()

  function handleLogout(event) {
    event.preventDefault()
    logout()
    navigate('/login', { replace: true })
  }

  return (
    <header className="topbar">
      <div className="topbar-leading">
        <button
          className="icon-button mobile-menu"
          type="button"
          aria-label="Abrir menú"
          onClick={onMenuClick}
        >
          <Icon name="menu" />
        </button>
        <div className="business-name">
          <b>{user?.business ?? 'Barbería Distrito 21'}</b>
          <span>Panel administrativo</span>
        </div>
      </div>

      <div className="top-actions">
        <button className="icon-button notification" type="button" aria-label="Notificaciones">
          <Icon name="bell" />
        </button>
        <a className="user" href="/logout" onClick={handleLogout} aria-label="Cerrar sesión">
          <span className="avatar">{user?.initials ?? 'AG'}</span>
          <div className="user-details">
            <b>{user?.name ?? 'Usuario Agendix'}</b>
            <span>{user?.roleLabel ?? 'Personal autorizado'}</span>
          </div>
        </a>
      </div>
    </header>
  )
}
