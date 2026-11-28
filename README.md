# Agendix

Sistema inteligente de gestión y agendamiento de citas para pequeños negocios.

## Estado actual

Las diez interfaces administrativas previstas están implementadas en `frontend/src`: Login, Dashboard, Agenda, Nueva cita, Detalle de cita, Reprogramar cita, Clientes, Servicios, Empleados y Horarios.

El frontend funciona actualmente con autenticación simulada, datos ficticios y persistencia local bajo `agendix.demo.store.v1`. No representa una solución de seguridad de producción ni sustituye la futura API Spring Boot.

La carpeta `backend/` permanece reservada. La documentación propia está en `documentacion/` y los proyectos de referencia permanecen fuera de este repositorio, en `../referencias/`.

## Tecnologías

- React, JavaScript, JSX y Vite.
- React Router DOM.
- CSS adaptado del prototipo administrativo Agendix.
- Futuro backend: Spring Boot, Java 21 y MySQL 8.

## Ejecutar el frontend

Desde PowerShell, utilizar `npm.cmd`:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Comandos de verificación:

```powershell
npm.cmd test
npm.cmd run build
```

Las pruebas usan `node:test`, almacenamiento en memoria y fechas controladas; no modifican el almacenamiento del navegador principal.

## Credenciales simuladas

- Administrador: `admin@agendix.local` / `Admin123!`
- Empleado: `empleado@agendix.local` / `Empleado123!`

Estas credenciales son exclusivamente ficticias para desarrollo local.

## Limitaciones actuales

- La persistencia es local y no ofrece transacciones, concurrencia ni aislamiento seguro por negocio.
- La autenticación real, autorización, validaciones definitivas y auditoría deben implementarse en Spring Security y el backend.
- La integración HTTP futura deberá sustituir los servicios locales por Fetch API sin modificar las interfaces.
- No se han configurado MySQL, Docker ni despliegues externos.
