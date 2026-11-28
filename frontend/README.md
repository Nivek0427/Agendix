# Agendix Frontend

Frontend administrativo de Agendix construido con React, JavaScript, JSX y Vite. La interfaz implementa las diez pantallas principales del prototipo administrativo y utiliza persistencia local únicamente para demostración académica.

## Requisitos

- Node.js compatible con Vite 8.
- npm disponible mediante `npm.cmd` en PowerShell.
- No se requiere backend para ejecutar la demostración.

## Comandos

Desde esta carpeta:

```powershell
npm.cmd install
npm.cmd run dev
npm.cmd run build
npm.cmd test
```

Las pruebas utilizan `node:test`, un loader local para resolver las importaciones de Vite y almacenamiento en memoria. No modifican el almacenamiento del navegador.

## Credenciales ficticias

- Administrador: `admin@agendix.local` / `Admin123!`
- Empleado: `empleado@agendix.local` / `Empleado123!`

Son credenciales simuladas para desarrollo. No representan autenticación segura ni deben reutilizarse en producción.

## Estructura

```text
src/
├── assets/ components/ context/ layout/
├── mocks/ pages/ routes/ services/
├── styles/ utils/ App.jsx main.jsx
tests/
```

Las páginas componen la interfaz, los servicios encapsulan el acceso a datos y `storageService.js` centraliza la persistencia demo bajo la clave `agendix.demo.store.v1`.

## Limitaciones actuales

- La autenticación, autorización y persistencia son simuladas en el navegador.
- No existen todavía peticiones Fetch ni integración con Spring Boot.
- La seguridad real por negocio, transacciones y concurrencia deben implementarse en el backend.
- Los datos demo no sustituyen MySQL 8.
