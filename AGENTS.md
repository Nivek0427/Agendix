# Agendix - Instrucciones del proyecto

## Contexto

Agendix es un sistema web administrativo para pequeños negocios que gestionan citas, como barberías, salones de belleza y centros de estética.

Solo tendrán acceso los administradores y empleados autorizados. Los clientes solicitan sus citas por canales externos y el personal del negocio las registra en Agendix.

Cada negocio debe gestionar sus datos de forma independiente. El aislamiento por negocio debe validarse siempre en el backend.

La documentación principal del proyecto está en `documentacion/`, utilizando rutas relativas a la raíz del repositorio. El Documento General se encuentra en `documentacion/DocumentoGeneral_Agendix.pdf`; las especificaciones OpenAPI y los diagramas C4 complementan dicha fuente, pero no la sustituyen.

Los proyectos de referencia no pertenecen al repositorio Agendix. Permanecen fuera de él, en `../referencias/` relativo a la raíz de este repositorio, es decir, en `AgendixWorkspace/referencias/`. No deben copiarse ni modificarse como parte del desarrollo.

Estado actual: fase de construcción de la base visual del frontend. React, Vite, React Router DOM y Git ya están inicializados. El backend todavía es únicamente un espacio reservado.

## Decisiones aprobadas

- Arquitectura general basada en la separación frontend/backend de CourtSync.
- Organización interna del frontend basada en GameZone.
- Organización interna del backend basada en TorneoDeFuerza.
- Diseño visual basado exclusivamente en el prototipo administrativo Agendix de Figma.
- Frontend: React, JavaScript, JSX y Vite.
- Navegación: React Router DOM.
- Futuras peticiones HTTP: Fetch API.
- Estado global: React Context únicamente cuando sea necesario.
- Estilos: reutilizar y adaptar el CSS del prototipo; evitar dependencias visuales innecesarias.
- Backend futuro: Spring Boot, Java 21 y MySQL 8.
- Recomendación de horarios inicialmente determinística, con un máximo de tres alternativas.

## Convenciones del frontend

La aplicación frontend deberá utilizar esta organización:

```text
frontend/
├── public/
├── src/
│   ├── assets/
│   ├── components/
│   │   ├── auth/
│   │   ├── common/
│   │   ├── dashboard/
│   │   ├── agenda/
│   │   ├── citas/
│   │   ├── clientes/
│   │   ├── servicios/
│   │   ├── empleados/
│   │   └── horarios/
│   ├── context/
│   ├── layout/
│   ├── pages/
│   ├── services/
│   ├── routes/
│   ├── utils/
│   ├── mocks/
│   ├── App.jsx
│   └── main.jsx
└── package.json
```

- `ProtectedRoute.jsx` debe ubicarse en `src/components/auth/`.
- Los componentes deben organizarse por módulo funcional.
- Las páginas representan composición y flujo visual; no deben contener acceso directo a datos.
- Los servicios deben encapsular las peticiones HTTP y la transformación de respuestas.
- Los datos simulados deben centralizarse en `src/mocks/`.
- No duplicar datos ficticios dentro de páginas o componentes.
- `context/` se utilizará solo para estado verdaderamente transversal, como autenticación y notificaciones.
- `utils/` contendrá formateadores, validaciones y funciones auxiliares sin responsabilidad de presentación.
- Se utilizarán componentes JSX y JavaScript; no se adoptará TypeScript para el frontend de esta fase.

## Rutas funcionales previstas

- `/login`
- `/dashboard`
- `/agenda`
- `/citas/nueva`
- `/citas/:id`
- `/citas/:id/reprogramar`
- `/clientes`
- `/servicios`
- `/empleados`
- `/horarios`

Las rutas privadas deben estar protegidas. Las acciones administrativas deben distinguir permisos de administrador y empleado.

## Reglas funcionales obligatorias

- Los clientes no tendrán acceso directo al sistema.
- Los usuarios serán administradores o empleados autorizados.
- Ningún usuario podrá acceder a información de otro negocio.
- Los estados de cita serán `PENDIENTE`, `CONFIRMADA`, `CANCELADA` y `COMPLETADA`.
- Solo se podrán cancelar citas pendientes o confirmadas.
- La cancelación requerirá al menos dos horas de anticipación; exactamente dos horas estará permitido.
- Una cita cancelada libera su horario.
- No se permitirán citas superpuestas para el mismo empleado.
- El servicio y el empleado deberán estar activos para nuevas citas.
- La duración del servicio deberá caber dentro de la jornada y disponibilidad del empleado.
- Los bloqueos no podrán solaparse con citas activas.
- La reprogramación deberá conservar la cita original si el nuevo horario no está disponible.
- Las recomendaciones deberán respetar jornada, duración, citas y bloqueos, y ofrecer como máximo tres alternativas.

## Arquitectura futura

La solución completa seguirá un monolito modular con separación por capas en Spring Boot:

```text
Agendix/
├── frontend/
├── backend/
└── documentacion/
```

Las referencias externas se consultan desde `../referencias/` y no se incluyen dentro de este repositorio.

El backend futuro deberá separar `controller`, `dto`, `entity`, `repository`, `service`, `security`, `mapper` y `exception`. La persistencia será MySQL 8 mediante Spring Data JPA. Las validaciones de autorización y pertenencia al negocio serán responsabilidad del backend.

## Dependencias instaladas del frontend

Versiones instaladas actualmente:

- `react`: `^19.3.1`
- `react-dom`: `^19.3.1`
- `react-router-dom`: `^7.18.7`
- `vite`: `^8.3.6`
- `@vitejs/plugin-react`: `^6.1.2`

No se instaló una librería de iconos o componentes visuales porque el CSS y los SVG del prototipo son suficientes.

## Comandos del frontend

Desde PowerShell se debe utilizar `npm.cmd`, porque la política local bloquea `npm.ps1`:

```powershell
cd C:\Users\liset\OneDrive\Desktop\AgendixWorkspace\Agendix\frontend
npm.cmd install
npm.cmd run dev
npm.cmd run build
```

El frontend ya fue inicializado. No se debe volver a ejecutar el scaffold de Vite ni instalar dependencias adicionales sin autorización.

## Restricciones

- No copiar lógica de negocio de CourtSync, GameZone ni TorneoDeFuerza.
- No reutilizar credenciales, secretos, tokens, URLs externas ni configuraciones sensibles de las referencias.
- No modificar proyectos de referencia ni documentación original.
- No instalar dependencias adicionales sin autorización.
- No reinicializar el frontend ni reemplazar su configuración base.
- No desarrollar el backend en esta fase.
- No configurar bases de datos ni Docker en esta fase.
- No ejecutar comandos destructivos.
- No colocar archivos fuera de la carpeta autorizada durante esta fase.

