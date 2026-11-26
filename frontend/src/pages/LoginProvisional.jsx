import { Link } from 'react-router-dom'

export function LoginProvisional() {
  return (
    <main className="app-shell">
      <section className="provisional-card" aria-labelledby="login-title">
        <span className="brand" aria-label="Agendix">
          <span className="brand-mark">A</span>
          Agendix
        </span>
        <span className="eyebrow">ACCESO PARA PERSONAL</span>
        <h1 id="login-title">Inicio de sesión provisional</h1>
        <p>
          La autenticación real se implementará con el backend Spring Boot y JWT en
          una fase posterior.
        </p>
        <div className="provisional-actions">
          <Link className="button button-primary" to="/">
            Volver al inicio
          </Link>
        </div>
      </section>
    </main>
  )
}
