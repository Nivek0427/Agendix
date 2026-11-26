import { Link } from 'react-router-dom'

export function InicioProvisional() {
  return (
    <main className="app-shell">
      <section className="provisional-card" aria-labelledby="page-title">
        <span className="brand" aria-label="Agendix">
          <span className="brand-mark">A</span>
          Agendix
        </span>
        <span className="eyebrow">BASE DEL FRONTEND</span>
        <h1 id="page-title">Sistema de gestión y agendamiento de citas</h1>
        <p>
          React, Vite y React Router están configurados. Las interfaces del prototipo
          administrativo se incorporarán en una fase posterior.
        </p>
        <div className="provisional-actions">
          <Link className="button button-primary" to="/login">
            Probar navegación
          </Link>
          <a className="button button-secondary" href="/">
            Inicio
          </a>
        </div>
        <p className="status-note">
          Estado: estructura inicial lista · datos y servicios aún no conectados.
        </p>
      </section>
    </main>
  )
}
