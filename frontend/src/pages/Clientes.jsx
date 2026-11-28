import { useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import ClientDetailPanel from '../components/clientes/ClientDetailPanel'
import ClientFormModal from '../components/clientes/ClientFormModal'
import ClientTable from '../components/clientes/ClientTable'
import { createClient, getClientHistory, getClients, normalizePhone, updateClient } from '../services/clienteService'

export default function Clientes() {
  const [clients, setClients] = useState(() => getClients()); const [query, setQuery] = useState(''); const [formClient, setFormClient] = useState(undefined); const [detailClient, setDetailClient] = useState(null); const [message, setMessage] = useState('')
  const refresh = () => setClients(getClients())
  const filteredClients = useMemo(() => { const normalizedQuery = query.trim().toLowerCase(); const phoneQuery = normalizePhone(query); if (!normalizedQuery) return clients; return clients.filter((client) => client.name.toLowerCase().includes(normalizedQuery) || (phoneQuery && normalizePhone(client.phone).includes(phoneQuery))) }, [clients, query])
  const summaries = useMemo(() => Object.fromEntries(clients.map((client) => { const history = getClientHistory(client.id); return [client.id, { total: history.length, lastDate: history[0] ? new Intl.DateTimeFormat('es-CO', { day: 'numeric', month: 'short', year: 'numeric' }).format(new Date(history[0].start)) : null }] })), [clients])
  const saveClient = async (form) => { if (formClient) updateClient({ id: formClient.id, ...form }); else createClient(form); refresh(); setMessage(formClient ? 'Cliente actualizado correctamente.' : 'Cliente registrado correctamente.') }
  const detailHistory = detailClient ? getClientHistory(detailClient.id) : []
  return <><div className="breadcrumb"><Link to="/dashboard">Panel principal</Link><span>›</span><b>Clientes</b></div><section className="page-header"><div><h1>Gestión de clientes</h1><p>Consulta y administra los contactos registrados por tu negocio.</p></div><button className="button button-primary" type="button" onClick={() => setFormClient(null)}>＋ Nuevo cliente</button></section>{message && <div className="alert success" role="status">{message}</div>}<section className="card"><div className="list-toolbar"><div className="search-bar"><input value={query} onChange={(event) => setQuery(event.target.value)} placeholder="Buscar por nombre o teléfono…" aria-label="Buscar clientes" /></div><span className="list-count">{filteredClients.length} de {clients.length} clientes</span></div><ClientTable clients={filteredClients} summaries={summaries} onEdit={setFormClient} onView={setDetailClient} /></section>{formClient !== undefined && <ClientFormModal client={formClient} onClose={() => setFormClient(undefined)} onSave={saveClient} />}{detailClient && <ClientDetailPanel client={detailClient} history={detailHistory} onClose={() => setDetailClient(null)} onEdit={(client) => { setDetailClient(null); setFormClient(client) }} />}</>
}
