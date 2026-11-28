import { useState } from 'react'
import { formatDateLabel } from '../../services/horarioService'

const initialForm = { date: '', endDate: '', start: '09:00', end: '10:00', reason: '' }
const toIso = (date, time) => new Date(`${date}T${time}:00`).toISOString()
const displayRange = (item) => {
  const finishDate = item.endAt ? item.endAt.slice(0, 10) : (item.endDate || item.date)
  return `${formatDateLabel(item.date)}${finishDate !== item.date ? ` — ${formatDateLabel(finishDate)}` : ''} · ${item.start} — ${item.end}`
}

export default function BlockManager({ blocks, onAdd, onEdit, onRemove, error }) {
  const [form, setForm] = useState(initialForm)
  const [editing, setEditing] = useState(null)
  const submit = (event) => {
    event.preventDefault()
    const payload = { ...form, startAt: toIso(form.date, form.start), endAt: toIso(form.endDate || form.date, form.end) }
    if (editing) onEdit({ ...payload, id: editing })
    else onAdd(payload)
    setEditing(null)
    setForm(initialForm)
  }
  const beginEdit = (item) => {
    setEditing(item.id)
    setForm({ date: item.date, endDate: item.endAt?.slice(0, 10) || item.endDate || item.date, start: item.start, end: item.end, reason: item.label })
  }
  const cancelEdit = () => { setEditing(null); setForm(initialForm) }
  return <article className="card schedule-panel">
    <div className="card-head"><div><h2>Bloqueos de disponibilidad</h2><p>Permisos, ausencias u otros intervalos del profesional.</p></div></div>
    <form className="inline-schedule-form block-form" onSubmit={submit}>
      <label className="field"><span className="required">Fecha inicio</span><input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} required /></label>
      <label className="field"><span>Hora inicio</span><input type="time" value={form.start} onChange={(e) => setForm({ ...form, start: e.target.value })} required /></label>
      <label className="field"><span className="required">Fecha fin</span><input type="date" value={form.endDate} onChange={(e) => setForm({ ...form, endDate: e.target.value })} required /></label>
      <label className="field"><span>Hora fin</span><input type="time" value={form.end} onChange={(e) => setForm({ ...form, end: e.target.value })} required /></label>
      <label className="field block-reason"><span className="required">Motivo</span><input value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} placeholder="Permiso personal" required /></label>
      <button className="button button-secondary" type="submit">{editing ? 'Guardar bloqueo' : '+ Añadir bloqueo'}</button>
      {editing && <button className="button button-ghost" type="button" onClick={cancelEdit}>Cancelar</button>}
    </form>
    {error && <div className="alert error form-error" role="alert">{error}</div>}
    <div className="config-list">{blocks.length ? blocks.map((item) => <div className="config-row" key={item.id}><span><b>{item.label}</b><small>{displayRange(item)}</small></span><span><button className="button button-ghost" type="button" onClick={() => beginEdit(item)}>Editar</button><button className="button button-ghost" type="button" onClick={() => onRemove(item.id)}>Retirar</button></span></div>) : <p className="empty-inline">No hay bloqueos configurados.</p>}</div>
  </article>
}
