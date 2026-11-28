# Pendientes de integración con Spring Boot

## Operaciones con contrato OpenAPI existente

El archivo `OpenApi_agendix.yaml` documenta actualmente:

- `GET /api/v1/citas/disponibilidad`.
- `POST /api/v1/citas`.
- `PATCH /api/v1/citas/{id}/reprogramacion`.
- `PATCH /api/v1/citas/{id}/cancelacion`.
- `PUT /api/v1/negocios/{id}/horarios`.
- `POST /api/v1/empleados/{id}/bloqueos`.

Los servicios frontend que deberán migrar primero son `citaService.js`, `horarioService.js` y la futura capa de autenticación. Sus firmas actuales pueden conservarse y reemplazar el cuerpo por Fetch API.

## Operaciones que requieren contratos adicionales

El YAML no define contratos definitivos para autenticación, negocios, clientes, servicios, empleados, asignaciones de servicios, jornadas individuales, descansos ni consulta de historial y eventos de actividad. No se inventan endpoints para estas operaciones en esta fase.

## Reglas que deben repetirse en backend

- Pertenencia de cada registro al negocio autenticado.
- Roles ADMINISTRADOR y EMPLEADO.
- Estados válidos de cita y transiciones permitidas.
- Cancelación con al menos dos horas, incluyendo exactamente dos horas.
- No solapamiento por empleado.
- Validación de jornada, descansos, bloqueos y duración del servicio.
- Servicio y empleado activos para nuevas citas.
- Conservación de duración y precio históricos.

## Reglas transaccionales

El backend debe validar disponibilidad y registrar una cita dentro de una transacción para impedir reservas simultáneas. La cancelación debe liberar disponibilidad sin borrar historial. Reprogramar debe actualizar solo después de validar el nuevo intervalo y conservar la cita original si falla.

## Diferencias del modelo demo

El frontend usa identificadores string y una estructura por negocio dentro de `agendix.demo.store.v1`. El OpenAPI usa identificadores numéricos y DTOs REST. La migración deberá mapear IDs, fechas con zona horaria y estados sin perder historial.

El modelo demo conserva `serviceDurationMinutes` y `servicePrice` en cada cita; estos campos deben corresponder a un snapshot histórico o a una estrategia equivalente en la base de datos.

## Sustitución de persistencia

Las páginas no deben conocer `localStorage`. La sustitución debe realizarse en los servicios, manteniendo respuestas normalizadas para Dashboard, Agenda, Clientes, Nueva cita y Horarios. Deben eliminarse las credenciales demo y trasladar secretos a configuración segura del backend.

## Cambios necesarios al sustituir la persistencia local

La migración de los servicios locales a Fetch API requerirá:

- Operaciones asíncronas y estados de carga.
- Manejo de errores HTTP y mensajes normalizados.
- Gestión de sesión, expiración y renovación de credenciales.
- Transformación entre identificadores locales y DTO del backend.
- Manejo consistente de fechas, horas y zonas horarias.
- Validaciones obligatorias en el backend, sin confiar en las validaciones visuales.
- Control transaccional y concurrencia para disponibilidad, reservas y cancelaciones.
- Reemplazo de credenciales demo por autenticación segura y configuración protegida.
