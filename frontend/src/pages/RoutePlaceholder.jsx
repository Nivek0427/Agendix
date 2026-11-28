import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export function RoutePlaceholder({ title, description, eyebrow = 'MÓDULO EN PREPARACIÓN' }) {
  const { user } = useAuth()

  return (
    <section className="route-placeholder">
      <div className="breadcrumb">
        <Link to="/dashboard">Panel principal</Link>
        <span>›</span>
        <b>{title}</b>
      </div>
      <div className="page-header">
        <div>
          <span className="eyebrow">{eyebrow}</span>
          <h1>{title}</h1>
          <p>{description}</p>
        </div>
      </div>
      <article className="card">
        <div className="card-head">
          <h2>Base visual disponible</h2>
          <span className="badge pending">Pendiente</span>
        </div>
        <p>
          Esta vista provisional ya está protegida para {user?.roleLabel?.toLowerCase()} y
          comparte el layout administrativo del prototipo. El contenido funcional se
          desarrollará en una fase posterior.
        </p>
      </article>
    </section>
  )
}
