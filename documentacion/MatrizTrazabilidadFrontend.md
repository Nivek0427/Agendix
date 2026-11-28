# Matriz de trazabilidad del frontend Agendix

## Criterio de clasificación

- **IMPLEMENTADO Y PROBADO EN FRONTEND**: existe una regla ejecutable y cuenta con evidencia automatizada o de navegador aislado.
- **IMPLEMENTADO PENDIENTE DE PRUEBA**: existe implementación, pero la evidencia de este cierre no cubre el escenario completo.
- **PARCIALMENTE IMPLEMENTADO**: existe una simulación o solo una parte del alcance.
- **PENDIENTE DE BACKEND**: la interfaz existe, pero la garantía solicitada depende de seguridad, persistencia, concurrencia o despliegue real.
- **NO IMPLEMENTADO**: no se encontró implementación comprobable.

La extracción estructurada del Documento General PDF no fue posible en este entorno. Esta matriz utiliza el catálogo autorizado de requerimientos incluido en las instrucciones de cierre, junto con el código, OpenAPI y C4 disponibles. No se presenta como transcripción completa del PDF.

## Requerimientos funcionales

| Código | Requerimiento original | Evidencia frontend | Estado | Observación |
|---|---|---|---|---|
| RF-01 | Inicio de sesión mediante correo y contraseña | `authService`, Login, prueba de credenciales | IMPLEMENTADO Y PROBADO EN FRONTEND | Autenticación simulada |
| RF-02 | Validación y rechazo de credenciales incorrectas | `authenticateMockUser`, prueba automatizada | IMPLEMENTADO Y PROBADO EN FRONTEND | |
| RF-03 | Cierre de sesión | `clearMockSession`, navegador aislado | IMPLEMENTADO Y PROBADO EN FRONTEND | |
| RF-04 | Permisos diferenciados administrador/empleado | `ProtectedRoute`, Sidebar, suite de roles | IMPLEMENTADO Y PROBADO EN FRONTEND | Seguridad real pendiente |
| RF-05 | Impedir acceso a información de otros negocios | `storageService`, separación de clientes simulada | PARCIALMENTE IMPLEMENTADO | Aislamiento seguro requiere backend |
| RF-06 | Resumen de citas del día | Dashboard y `dashboardService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Indicadores dinámicos |
| RF-07 | Cantidades pendientes, confirmadas y canceladas | Dashboard | IMPLEMENTADO Y PROBADO EN FRONTEND | Estados derivados de datos |
| RF-08 | Próximas citas con horario, cliente, servicio y empleado | Dashboard | IMPLEMENTADO Y PROBADO EN FRONTEND | Navegación browser verificada |
| RF-09 | Agenda organizada por fechas y horarios | Agenda y WeekCalendar | IMPLEMENTADO PENDIENTE DE PRUEBA | Carga y responsive verificadas; falta prueba exhaustiva de interacción |
| RF-10 | Filtros por fecha, empleado y estado | AgendaToolbar | IMPLEMENTADO PENDIENTE DE PRUEBA | Código funcional, interacción no cubierta por suite |
| RF-11 | Registro manual de citas | NuevaCita y `createAppointment` | IMPLEMENTADO Y PROBADO EN FRONTEND | Registro válido automatizado |
| RF-12 | Comprobación de disponibilidad antes de registrar | `getAvailableSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Revalidación antes de guardar |
| RF-13 | Prevención de citas superpuestas del mismo empleado | `createAppointment` | IMPLEMENTADO Y PROBADO EN FRONTEND | También se acepta simultaneidad entre empleados |
| RF-14 | Duración dentro del horario disponible | `getAvailableSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Caso incompatible automatizado |
| RF-15 | Consulta del detalle de una cita | DetalleCita | IMPLEMENTADO PENDIENTE DE PRUEBA | Ruta implementada; falta escenario automatizado |
| RF-16 | Reprogramación con disponibilidad | ReprogramarCita y `rescheduleAppointment` | IMPLEMENTADO Y PROBADO EN FRONTEND | Profesional conservado |
| RF-17 | Conservación original si falla reprogramación | `rescheduleAppointment` | IMPLEMENTADO Y PROBADO EN FRONTEND | Se verifica fecha, profesional e historial |
| RF-18 | Cancelación conforme a reglas | `updateAppointmentStatus` | IMPLEMENTADO Y PROBADO EN FRONTEND | Exactamente dos horas y menos de dos horas |
| RF-19 | Actualización de estado y liberación al cancelar | Cita, Agenda y servicio | IMPLEMENTADO Y PROBADO EN FRONTEND | Horario vuelve a estar disponible |
| RF-20 | Estados PENDIENTE, CONFIRMADA, CANCELADA y COMPLETADA | Badges, transiciones y datos | IMPLEMENTADO Y PROBADO EN FRONTEND | Transiciones inválidas rechazadas |
| RF-21 | Registro con nombre y teléfono obligatorios | Clientes y `clienteService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Validaciones automatizadas |
| RF-22 | Correo electrónico opcional | `clienteService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Vacío aceptado, formato inválido rechazado |
| RF-23 | Consulta y búsqueda por nombre o teléfono | Clientes y normalización telefónica | IMPLEMENTADO PENDIENTE DE PRUEBA | Código implementado; falta prueba UI específica |
| RF-24 | Actualización de información de contacto | `updateClient` | IMPLEMENTADO Y PROBADO EN FRONTEND | ID e historial conservados |
| RF-25 | Consulta del historial de citas del cliente | `getClientHistory` | IMPLEMENTADO Y PROBADO EN FRONTEND | Historial derivado de citas |
| RF-26 | Registro de servicios | `createService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Validaciones cubiertas |
| RF-27 | Consulta y modificación de servicios | Servicios y `updateService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Edición validada |
| RF-28 | Activación/desactivación sin borrar historial | `setServiceActive` | IMPLEMENTADO Y PROBADO EN FRONTEND | Historial queda almacenado |
| RF-29 | Impedir nuevas citas para servicios inactivos | `getAvailableSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Caso automatizado |
| RF-30 | Registro de empleados y datos básicos | `createEmployee` | IMPLEMENTADO Y PROBADO EN FRONTEND | Validaciones cubiertas |
| RF-31 | Consulta y actualización de empleados | `updateEmployee` | IMPLEMENTADO Y PROBADO EN FRONTEND | Caso automatizado |
| RF-32 | Asignación de uno o varios servicios | `serviceIds` | IMPLEMENTADO Y PROBADO EN FRONTEND | Duplicados eliminados |
| RF-33 | Activación/desactivación de empleados | `setEmployeeActive` | IMPLEMENTADO Y PROBADO EN FRONTEND | Registros inactivos no reservables |
| RF-34 | Impedir nuevas citas para empleados inactivos | `getAvailableSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Caso automatizado |
| RF-35 | Configuración del horario del negocio | `updateBusinessHours` | IMPLEMENTADO Y PROBADO EN FRONTEND | Validación de rangos y días cerrados |
| RF-36 | Jornadas laborales y descansos individuales | `horarioService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Conflictos cubiertos |
| RF-37 | Registro de bloqueos por descanso, permiso o ausencia | `BlockManager`, `addBlock` | IMPLEMENTADO Y PROBADO EN FRONTEND | Soporta multijornada |
| RF-38 | Impedir bloqueos incompatibles con citas activas | `addBlock`, `updateBlock` | IMPLEMENTADO Y PROBADO EN FRONTEND | Conflicto rechazado |
| RF-39 | Visualización de horarios disponibles y ocupados | Agenda, SlotPicker y disponibilidad | IMPLEMENTADO PENDIENTE DE PRUEBA | Cálculo implementado; falta prueba visual completa |
| RF-40 | Actualizar disponibilidad tras operaciones de citas | `storageService`, `citaService` | IMPLEMENTADO Y PROBADO EN FRONTEND | Registro, cancelación y revalidación cubiertos |
| RF-41 | Analizar disponibilidad por empleado, duración y citas | `getAvailableSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Incluye jornada, descansos y bloqueos |
| RF-42 | Presentar hasta tres horarios alternativos | `getRecommendedSlots` | IMPLEMENTADO Y PROBADO EN FRONTEND | Prueba de máximo tres resultados |
| RF-43 | Priorizar espacios libres aprovechables | puntuación de recomendaciones | IMPLEMENTADO Y PROBADO EN FRONTEND | Prioriza huecos adyacentes a citas |
| RF-44 | Revalidar recomendación antes de confirmar | `createAppointment` y reprogramación | IMPLEMENTADO Y PROBADO EN FRONTEND | Disponibilidad se consulta nuevamente al guardar |

## Historias de usuario

| Código | Historia | RF relacionados | Estado | Evidencia |
|---|---|---|---|---|
| HU-01 | Inicio y cierre de sesión | RF-01 a RF-03 | IMPLEMENTADO Y PROBADO EN FRONTEND | Suite y navegador |
| HU-02 | Permisos y aislamiento por negocio | RF-04 a RF-05 | PARCIALMENTE IMPLEMENTADO | Rol local probado; seguridad backend pendiente |
| HU-03 | Consulta del panel principal | RF-06 a RF-08 | IMPLEMENTADO Y PROBADO EN FRONTEND | Dashboard probado |
| HU-04 | Consulta de agenda y filtros | RF-09 a RF-10 | IMPLEMENTADO PENDIENTE DE PRUEBA | Interfaz disponible |
| HU-05 | Registro de citas | RF-11 a RF-14 | IMPLEMENTADO Y PROBADO EN FRONTEND | Suite de reglas |
| HU-06 | Consulta del detalle de una cita | RF-15 | IMPLEMENTADO PENDIENTE DE PRUEBA | Ruta disponible |
| HU-07 | Reprogramación de citas | RF-16 a RF-17 | IMPLEMENTADO Y PROBADO EN FRONTEND | Éxito y rechazo preservando datos |
| HU-08 | Cancelación y estados | RF-18 a RF-20 | IMPLEMENTADO Y PROBADO EN FRONTEND | Reglas e historial |
| HU-09 | Gestión de clientes | RF-21 a RF-25 | IMPLEMENTADO Y PROBADO EN FRONTEND | Suite de validaciones y persistencia aislada |
| HU-10 | Gestión de servicios | RF-26 a RF-29 | IMPLEMENTADO Y PROBADO EN FRONTEND | Suite de servicios |
| HU-11 | Gestión de empleados | RF-30 a RF-34 | IMPLEMENTADO Y PROBADO EN FRONTEND | Suite de empleados |
| HU-12 | Configuración del horario del negocio | RF-35 | IMPLEMENTADO Y PROBADO EN FRONTEND | Horarios probados |
| HU-13 | Jornadas y descansos | RF-36 | IMPLEMENTADO Y PROBADO EN FRONTEND | Conflictos probados |
| HU-14 | Bloqueos y disponibilidad | RF-37 a RF-40 | IMPLEMENTADO Y PROBADO EN FRONTEND | Bloqueos multijornada probados |
| HU-15 | Recomendación de horarios | RF-41 a RF-44 | IMPLEMENTADO Y PROBADO EN FRONTEND | Máximo, priorización y revalidación |

## Requerimientos no funcionales

| Código | Categoría y métrica original | Evaluación | Estado |
|---|---|---|---|
| RNF-01 | Rendimiento: 95 % de consultas de disponibilidad en máximo 2 s con 50 usuarios concurrentes | No existe benchmark ni carga concurrente | PENDIENTE DE BACKEND |
| RNF-02 | Seguridad: rechazo del 100 % de accesos no autorizados | Solo se probó protección visual simulada | PENDIENTE DE BACKEND |
| RNF-03 | Disponibilidad: mínimo mensual de 99,5 % | No evaluable sin despliegue | PENDIENTE DE BACKEND |
| RNF-04 | Usabilidad: 90 % completa registro en máximo 2 min | No se realizó prueba con usuarios | PARCIALMENTE IMPLEMENTADO |
| RNF-05 | Mantenibilidad: reglas modificables en máximo 4 h y cobertura mínima de 80 % en módulos críticos | Hay separación y suite automatizada, pero no medición de tiempo ni cobertura 80 % | PARCIALMENTE IMPLEMENTADO |
| RNF-06 | Escalabilidad: 100 usuarios, 95 % de operaciones bajo 3 s y ausencia de duplicados | Requiere backend, concurrencia y pruebas de carga | PENDIENTE DE BACKEND |
| RNF-07 | Seguridad y protección de datos: rechazo del 100 % de accesos no autorizados a información personal | `localStorage` no ofrece protección real | PENDIENTE DE BACKEND |

La revisión responsive se registra como comprobación complementaria de calidad y no se utiliza para declarar satisfecho RNF-05. La conservación histórica de precio y duración, la puntuación de recomendaciones y los avisos de desactivación son decisiones técnicas complementarias.
