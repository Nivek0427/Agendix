import { useState } from 'react'
import { Link, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Icon } from '../components/common/Icon'

export function Login() {
  const navigate = useNavigate()
  const location = useLocation()
  const { login } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [remember, setRemember] = useState(true)
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  function handleSubmit(event) {
    event.preventDefault()
    setError('')

    if (!email.trim() || !password) {
      setError('Ingresa tu correo electrónico y contraseña.')
      return
    }

    setIsSubmitting(true)

    try {
      login(email, password, remember)
      const destination = location.state?.from?.pathname ?? '/dashboard'
      navigate(destination, { replace: true })
    } catch (authError) {
      setError(authError.message)
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="login-layout">
      <section className="login-form-panel">
        <div className="login-form-wrap">
          <Link className="brand brand-dark" to="/login" aria-label="Agendix, inicio">
            <span className="brand-mark">A</span>
            <span>Agendix</span>
          </Link>

          <div className="login-copy">
            <span className="eyebrow">ACCESO PARA PERSONAL</span>
            <h1>Bienvenido a Agendix</h1>
            <p>Organiza la agenda de tu negocio de forma simple, clara y eficiente.</p>
          </div>

          <form className="login-form" onSubmit={handleSubmit} noValidate>
            <label className="field">
              <span>Correo electrónico</span>
              <span className="input-wrap">
                <Icon className="input-icon" name="mail" />
                <input
                  type="email"
                  value={email}
                  autoComplete="email"
                  onChange={(event) => setEmail(event.target.value)}
                  placeholder="tu-correo@agendix.local"
                  required
                />
              </span>
            </label>

            <label className="field">
              <span>Contraseña</span>
              <span className="input-wrap">
                <Icon className="input-icon" name="lock" />
                <input
                  type={showPassword ? 'text' : 'password'}
                  value={password}
                  autoComplete="current-password"
                  onChange={(event) => setPassword(event.target.value)}
                  placeholder="Ingresa tu contraseña"
                  required
                />
                <button
                  className="icon-button password-toggle"
                  type="button"
                  aria-label={showPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'}
                  onClick={() => setShowPassword((visible) => !visible)}
                >
                  <Icon name={showPassword ? 'eyeOff' : 'eye'} />
                </button>
              </span>
            </label>

            <label className="check-row">
              <input
                type="checkbox"
                checked={remember}
                onChange={(event) => setRemember(event.target.checked)}
              />
              <span>Recordarme en este dispositivo</span>
            </label>

            {error && (
              <div className="auth-error" role="alert">
                <strong>No fue posible iniciar sesión</strong>
                <span>{error}</span>
              </div>
            )}

            <button className="button button-primary button-lg button-full" type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Validando…' : 'Iniciar sesión'}
              {!isSubmitting && <Icon name="arrowRight" />}
            </button>
          </form>

          <p className="demo-note">
            <span /> Acceso de demostración · Credenciales simuladas para esta fase
          </p>
          <p className="login-footer">© 2026 Agendix · Tu tiempo, mejor organizado</p>
        </div>
      </section>

      <aside className="login-visual">
        <div className="visual-content">
          <span className="visual-kicker">TU NEGOCIO, EN ORDEN</span>
          <h2>
            Cada cita.
            <br />
            Cada cliente.
            <br />
            <em>Todo en un lugar.</em>
          </h2>
          <div className="floating-agenda">
            <div className="floating-head">
              <div>
                <b>Miércoles, 18 nov.</b>
                <span>Agenda de hoy</span>
              </div>
              <span className="online-dot">En curso</span>
            </div>
            <div className="timeline-row">
              <time>9:00</time>
              <div className="appointment purple">
                <b>María Fernanda</b>
                <span>Corte y barba · Andrés</span>
              </div>
            </div>
            <div className="timeline-row">
              <time>10:30</time>
              <div className="appointment green">
                <b>Laura Gómez</b>
                <span>Corte clásico · Andrés</span>
              </div>
            </div>
            <div className="timeline-row">
              <time>12:00</time>
              <div className="appointment muted">
                <b>Descanso</b>
                <span>Bloque no disponible</span>
              </div>
            </div>
            <div className="timeline-row">
              <time>2:30</time>
              <div className="appointment amber">
                <b>Diego Vargas</b>
                <span>Corte premium · Felipe</span>
              </div>
            </div>
          </div>
          <div className="trust-row">
            <span>Agenda clara</span><i /><span>Equipo coordinado</span><i /><span>Más tiempo para ti</span>
          </div>
        </div>
      </aside>
    </main>
  )
}
