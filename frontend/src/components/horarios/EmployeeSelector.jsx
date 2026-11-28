export default function EmployeeSelector({ employees, selectedId, onSelect }) {
  return <article className="card"><div className="card-head"><h3>Seleccionar empleado</h3></div><div className="employee-selector">{employees.map((employee) => <button className={`employee-option ${employee.id === selectedId ? 'active' : ''}`} type="button" key={employee.id} onClick={() => onSelect(employee.id)}><span className="avatar">{employee.initials}</span><div><b>{employee.name}</b><span>{employee.role} · {employee.active === false ? 'Inactivo' : 'Activo'}</span></div></button>)}</div></article>
}
