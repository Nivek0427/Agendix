# Agendix Backend

Base inicial del backend de Agendix para el Parcial 2 de Ingeniería de Software II.

## Tecnologías

- Java 21.
- Spring Boot 4.0.5.
- Maven Wrapper.
- Spring Web MVC.
- Spring Data JPA e Hibernate.
- MySQL 8.
- Spring Validation.
- Spring Security, prevista para la fase de autenticación.
- Flyway para migraciones controladas.

## Requisitos

- JDK 21 configurado localmente.
- MySQL 8 disponible para las fases que requieran persistencia.
- No es necesario instalar Maven globalmente; se utilizará Maven Wrapper.

## Estructura prevista

```text
src/main/java/com/agendix/
├── config/
├── controller/
├── dto/request/
├── dto/response/
├── entity/
├── enums/
├── exception/
├── mapper/
├── repository/
├── security/
├── service/
└── service/serviceimpl/
```

La organización sigue el monolito modular en capas y la convención de `service/serviceimpl` de TorneoDeFuerza.

## Variables de entorno

La configuración utiliza estas variables:

- `DB_URL`, por defecto orientada a `agendix_db`.
- `DB_USERNAME`.
- `DB_PASSWORD`.
- `FLYWAY_URL`.
- `FLYWAY_USERNAME`.
- `FLYWAY_PASSWORD`.
- `SPRING_FLYWAY_ENABLED`, con valor predeterminado `false`.

No se deben almacenar credenciales en este repositorio.

## Comandos

Desde PowerShell:

```powershell
.\mvnw.cmd --version
.\mvnw.cmd clean compile
.\mvnw.cmd test
```

## Estado actual

Fase B3: entidades JPA, enumeraciones, clave compuesta y repositorios preparados. Las migraciones V1 y V2 fueron aplicadas y verificadas contra la base de desarrollo por el usuario. Todavía no se han implementado DTOs, reglas de negocio, controladores REST ni autenticación JWT.

Las migraciones versionadas son:

1. `V1__crear_esquema_inicial.sql`: crea las 13 tablas del modelo, sus claves, restricciones e índices.
2. `V2__insertar_roles_iniciales.sql`: registra únicamente los roles `ADMINISTRADOR` y `EMPLEADO`.

El orden previsto es V1 y luego V2. Flyway permanece desactivado por defecto y puede habilitarse explícitamente mediante `SPRING_FLYWAY_ENABLED=true` en un entorno autorizado. La configuración mantiene `ddl-auto=validate`, `open-in-view=false` y `clean-disabled=true`; no se usa `create`, `create-drop` ni `update`.

## Migraciones y esquema

V1 crea, en orden de dependencias, `negocios`, `roles`, `usuarios`, `clientes`, `servicios`, `empleados`, `empleado_servicio`, `horarios_negocio`, `horarios_empleado`, `descansos_empleado`, `bloqueos_disponibilidad`, `citas` e `historial_citas`. Todas las tablas son InnoDB y usan `utf8mb4`. Las claves son `BIGINT`, las enumeraciones se almacenan como texto y los borrados de relaciones son restrictivos.

Las columnas `created_at` y `updated_at` son obligatorias y serán administradas por la aplicación cuando se implementen las entidades. Las reglas de estado, intervalos, precios, duraciones y días de semana están expresadas mediante restricciones `CHECK`. Los índices compuestos cubren las consultas previstas de agenda, disponibilidad e historial.

### Procedimiento futuro y seguro

Cuando se autorice la ejecución contra una base de datos de desarrollo:

1. Confirmar que `DB_URL` apunta exclusivamente a `agendix_db`, revisar un respaldo y verificar que el usuario no apunta a un entorno compartido.
2. Revisar los scripts versionados y el historial de Flyway; no editar una migración ya aplicada.
3. Definir localmente `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `FLYWAY_URL`, `FLYWAY_USERNAME`, `FLYWAY_PASSWORD` y `SPRING_FLYWAY_ENABLED=true` sin escribir sus valores en el repositorio.
4. Ejecutar la aplicación con autorización explícita para que Flyway aplique V1 y V2. No se ejecutará `flyway clean` ni se permitirá DDL destructivo.
5. Comprobar el esquema y la tabla `flyway_schema_history` antes de continuar con las entidades.

MySQL puede confirmar implícitamente ciertas operaciones DDL y una migración parcialmente ejecutada puede dejar cambios persistidos aunque falle posteriormente. Por ello, las migraciones deben probarse primero en una base aislada, conservarse versionadas y ejecutarse con una cuenta controlada. La cuenta de la aplicación debería tener permisos DML limitados; la cuenta que ejecute migraciones debe autorizarse separadamente con los permisos DDL necesarios.

### Comandos SQL propuestos, no ejecutados

Estos comandos son una propuesta para una instalación local futura. El marcador de contraseña debe reemplazarse únicamente fuera del repositorio:

```sql
CREATE DATABASE IF NOT EXISTS agendix_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'agendix_dev'@'localhost'
    IDENTIFIED BY '<DEFINIR_LOCALMENTE_Y_NO_VERSIONAR>';

GRANT SELECT, INSERT, UPDATE, DELETE
    ON agendix_db.* TO 'agendix_dev'@'localhost';

FLUSH PRIVILEGES;
```

Estos comandos no fueron ejecutados en esta fase. La ejecución de migraciones requerirá una cuenta separada o una autorización temporal con privilegios DDL; no se deben conceder esos privilegios a la cuenta normal de la aplicación sin una decisión documentada.

### Cuentas MySQL previstas

Se utilizarán dos cuentas limitadas exclusivamente a `agendix_db`:

- `agendix_dev`: `SELECT`, `INSERT`, `UPDATE` y `DELETE`. Será la cuenta normal de la aplicación.
- `agendix_migrator`: `SELECT`, `INSERT`, `UPDATE`, `CREATE`, `ALTER`, `INDEX` y `REFERENCES`. Será utilizada únicamente para ejecutar migraciones autorizadas.

Ninguna cuenta tendrá permisos globales ni `DROP`. Las contraseñas se definirán localmente y no se almacenarán en el repositorio.

### Procedimiento PowerShell para la primera ejecución

No se deben escribir contraseñas en comandos, archivos, logs ni en este repositorio. El siguiente procedimiento solicita ambas contraseñas de forma privada y las mantiene únicamente en las variables de entorno del proceso actual:

```powershell
$ErrorActionPreference = 'Stop'
$env:DB_URL = 'jdbc:mysql://localhost:3306/agendix_db?serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true'
$env:DB_USERNAME = 'agendix_dev'
$env:FLYWAY_URL = 'jdbc:mysql://localhost:3306/agendix_db?serverTimezone=America/Bogota&useSSL=false&allowPublicKeyRetrieval=true'
$env:FLYWAY_USERNAME = 'agendix_migrator'
$env:SPRING_FLYWAY_ENABLED = 'true'

$dbPasswordSecure = Read-Host 'Contraseña de agendix_dev' -AsSecureString
$flywayPasswordSecure = Read-Host 'Contraseña de agendix_migrator' -AsSecureString

function ConvertTo-PlainText([Security.SecureString] $secureValue) {
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureValue)
    try {
        return [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    }
    finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    }
}

$env:DB_PASSWORD = ConvertTo-PlainText $dbPasswordSecure
$env:FLYWAY_PASSWORD = ConvertTo-PlainText $flywayPasswordSecure
try {
    .\mvnw.cmd spring-boot:run
}
finally {
    Remove-Item Env:DB_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:FLYWAY_PASSWORD -ErrorAction SilentlyContinue
    Remove-Item Env:DB_URL, Env:DB_USERNAME, Env:FLYWAY_URL, Env:FLYWAY_USERNAME, Env:SPRING_FLYWAY_ENABLED -ErrorAction SilentlyContinue
    $dbPasswordSecure.Dispose()
    $flywayPasswordSecure.Dispose()
}
```

Antes de ejecutar el procedimiento, confirmar manualmente que el servidor es `localhost:3306`, la base seleccionada es `agendix_db`, está vacía y ambas cuentas corresponden a los usuarios previstos. El arranque autorizado ejecutará únicamente V1 y V2 mediante Flyway. Si la aplicación informa un error de migración, detenerla y no ejecutar `clean`, `repair`, `DROP`, `TRUNCATE`, `DELETE` ni recrear el esquema automáticamente.

## Decisiones para B3

- `BIGINT` se mapeará mediante `Long`.
- `TINYINT` de `dia_semana` se mapeará mediante `Byte`.
- `DECIMAL(12,2)` se mapeará mediante `BigDecimal`.
- `DATETIME` se mapeará mediante `LocalDateTime`.
- `TIME` se mapeará mediante `LocalTime`.
- Las enumeraciones utilizarán `@Enumerated(EnumType.STRING)`.
- Se verificará la compatibilidad del mapeo de enumeraciones con `VARCHAR(20)` en MySQL mediante Hibernate.
- Las claves foráneas simples requieren validaciones adicionales de pertenencia al negocio.
- La prevención de citas superpuestas requiere coordinación transaccional y no depende exclusivamente de los índices.

## Entidades y repositorios de B3

El backend contiene las 13 entidades correspondientes exactamente al esquema físico:

| Entidad Java | Tabla SQL |
|---|---|
| `Negocio` | `negocios` |
| `Rol` | `roles` |
| `Usuario` | `usuarios` |
| `Cliente` | `clientes` |
| `Servicio` | `servicios` |
| `Empleado` | `empleados` |
| `EmpleadoServicio` | `empleado_servicio` |
| `HorarioNegocio` | `horarios_negocio` |
| `HorarioEmpleado` | `horarios_empleado` |
| `DescansoEmpleado` | `descansos_empleado` |
| `BloqueoDisponibilidad` | `bloqueos_disponibilidad` |
| `Cita` | `citas` |
| `HistorialCita` | `historial_citas` |

Las enumeraciones `NombreRol`, `EstadoCita` y `TipoEventoCita` se persisten con `@Enumerated(EnumType.STRING)` y `@JdbcTypeCode(SqlTypes.VARCHAR)` para conservar el almacenamiento textual en MySQL. `EmpleadoServicio` utiliza `EmpleadoServicioId` con `@EmbeddedId` y `@MapsId`, sin identificador adicional.

Las asociaciones son `LAZY`, no utilizan `CascadeType.REMOVE`, `CascadeType.ALL` ni `orphanRemoval`, y se mantienen unidireccionales cuando no es necesaria una colección inversa. La relación `Empleado.usuario` es opcional y única. `passwordHash` no se incluye en representaciones de salida ni en `toString()`.

La auditoría se implementa mediante callbacks JPA en `AuditableEntity` y `CreatedAtEntity`. Las fechas se generan con `America/Bogota` y precisión de segundos, compatible con `DATETIME` sin fracciones. Solo se auditan las tablas que contienen las columnas correspondientes en V1.

Los repositorios incluyen búsquedas por negocio, activos, correo, rol, teléfono, horarios, descansos, bloqueos, citas e historial. `EmpleadoRepository` prepara bloqueo `PESSIMISTIC_WRITE` por empleado y negocio. `CitaRepository` prepara detección de superposición con `inicioExistente < finSolicitado`, `finExistente > inicioSolicitado`, estados `PENDIENTE`/`CONFIRMADA` y variante que excluye la cita original.

Estas consultas deben ejecutarse dentro de una transacción junto con la escritura. Los intervalos consecutivos no se consideran superpuestos. Los índices no sustituyen la coordinación transaccional; el aislamiento y el orden de bloqueos se definirán en la implementación de servicios.

## Arranque local de B3

El script [scripts/start-dev.ps1](./scripts/start-dev.ps1) solicita de forma privada la contraseña de `agendix_dev`, usa exclusivamente `127.0.0.1:3306/agendix_db`, activa el perfil `dev`, fija `SPRING_FLYWAY_ENABLED=false` y ejecuta Maven Wrapper. Las variables temporales se restauran o eliminan mediante `finally`.

Desde PowerShell:

```powershell
Set-Location backend
.\scripts\start-dev.ps1
```

No se deben proporcionar contraseñas por el chat ni almacenarlas en archivos. Este arranque no ejecuta Flyway y conserva `ddl-auto=validate`. La validación real de las 13 entidades contra MySQL debe realizarse con este procedimiento y con autorización explícita del usuario.

Flyway 11.8.2 reporta una advertencia de compatibilidad al trabajar con MySQL 8.4; las migraciones fueron aplicadas correctamente en la base de desarrollo, pero la advertencia debe mantenerse registrada para seguimiento.

## Pendientes para B4.2

- DTOs de request/response y mappers.
- Servicios transaccionales y validaciones de pertenencia al negocio.
- Controladores REST conforme al contrato OpenAPI.
- Manejo centralizado de excepciones.
- Seguridad Spring Security y JWT.
- Pruebas de contexto y validación real de Hibernate contra MySQL mediante `ddl-auto=validate`.
## Fase B4.1: infraestructura de aplicacion

B3 fue verificada por el usuario mediante el arranque de Spring Boot con Java 21, MySQL 8.4.13, Hibernate ORM 7.2.7.Final, las 13 entidades y los 13 repositorios JPA. EntityManagerFactory y HikariCP inicializaron correctamente, Flyway permanecio deshabilitado y `ddl-auto=validate` estuvo activo.

Esta fase agrega DTOs de entrada y respuesta en `src/main/java/com/agendix/dto/`, mappers manuales en `src/main/java/com/agendix/mapper/`, excepciones de aplicacion en `src/main/java/com/agendix/exception/` y `GlobalExceptionHandler` con `@RestControllerAdvice`.

Los DTOs de entrada respetan las restricciones de OpenAPI cuando existen: clientes, citas, reprogramacion, disponibilidad, horarios y bloqueos. Los identificadores de negocio, roles, estados internos, precios historicos y usuario autenticado no son aceptados como datos de confianza desde el cliente; seran resueltos y validados por los servicios.

Las validaciones Bean Validation cubren estructura, obligatoriedad, longitudes, correo, telefono, rangos, duraciones e intervalos. Las reglas de pertenencia al negocio, disponibilidad, compatibilidad empleado-servicio, cancelacion y concurrencia siguen pendientes de implementarse en servicios transaccionales.

Las respuestas no incluyen `passwordHash`, contrasenas, secretos JWT, relaciones recursivas ni detalles internos de Hibernate. Los mappers no consultan repositorios y reciben entidades previamente resueltas por la capa superior.

El manejo global prepara respuestas 400, 401, 403, 404, 409, 422 y 500 con el formato `ErrorResponse`. OpenAPI define explicitamente 400, 401, 409 y 422; los codigos 403, 404 y 500 se documentan como ampliaciones internas aprobadas para completar el manejo de errores. Los errores producidos directamente por filtros de Spring Security requeriran configuracion especifica durante B4.2.

Se agregaron 8 pruebas unitarias aisladas. No utilizan H2, no se conectan a MySQL y no modifican `agendix_db`. La ejecucion actual reporta 8 pruebas exitosas y 0 fallidas.

El arranque local documentado para B3 puede ejecutarse con:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\start-dev.ps1"
```

El script solicita la contrasena de `agendix_dev` de forma privada, utiliza IPv4 local, mantiene Flyway deshabilitado y restaura las variables temporales. La politica de ejecucion solo se aplica a ese proceso y no se modifica permanentemente.

### Discrepancias y pendientes

- El contrato OpenAPI contiene operaciones de citas, disponibilidad, horarios y bloqueos; las respuestas de clientes, servicios, empleados, descansos, historial y dashboard se prepararon como DTOs internos alineados con el esquema SQL y deberan documentarse al crear sus controladores.
- La entidad `Cita` no tiene una columna `codigo`; `CitaMapper` recibe el codigo generado por el servicio para no inventar persistencia adicional.
- No se implementaron servicios de negocio, controladores funcionales, autenticacion JWT ni pruebas de contexto contra MySQL.

## Fase B4.2: autenticacion y seguridad

La autenticacion utiliza `SecurityFilterChain`, sesiones `STATELESS`, Bearer JWT y capacidades Nimbus integradas en Spring Security. No se utiliza `WebSecurityConfigurerAdapter`, JJWT ni autenticacion HTTP Basic.

Dependencias agregadas:

- `spring-boot-starter-oauth2-resource-server`: validacion JWT y soporte Nimbus gestionado por Spring Boot.
- `spring-security-test`: soporte de pruebas de seguridad.

Las contrasenas de usuarios se verifican mediante `BCryptPasswordEncoder` con costo 12 y `matches()`. Nunca se comparan como texto plano ni se devuelven en respuestas o tokens.

### JWT

El token usa HS256 y requiere `JWT_SECRET` externo, codificado en Base64 y con minimo 256 bits. No existe una clave predeterminada en el repositorio. El token expira por defecto en 900 segundos (15 minutos) y contiene:

- `sub`: identificador del usuario.
- `negocioId`.
- `empleadoId`, cuando corresponde.
- `rol`.
- `iat`, `exp`, `iss` y `jti`.

El issuer predeterminado es `https://agendix.local` como identificador URI local; puede cambiarse mediante `JWT_ISSUER`. La firma, algoritmo HS256, issuer y expiracion se validan mediante `JwtDecoder`.

La validacion Bearer tambien consulta el usuario y el negocio para rechazar tokens de usuarios o negocios desactivados y detectar cambios de rol. Esto permite invalidacion efectiva por estado durante la vida del token, aunque los servicios deberan volver a comprobar la pertenencia de cada recurso.

### Endpoints de autenticacion

`POST /api/v1/auth/login` recibe `LoginRequest` y devuelve `LoginResponse` con el Bearer token, su expiracion y el usuario sin `passwordHash`.

`GET /api/v1/auth/me` requiere un Bearer valido y devuelve el perfil del usuario autenticado.

No se implementa registro publico, logout con revocacion, refresh tokens ni almacenamiento de sesiones. El logout sin estado consiste en eliminar el token del cliente; la revocacion inmediata futura requeriria una decision de arquitectura y almacenamiento adicional.

### Roles y aislamiento

Los roles se convierten en `ROLE_ADMINISTRADOR` y `ROLE_EMPLEADO`. Todas las rutas, excepto login, requieren autenticacion. `CurrentUser` expone de forma reutilizable usuario, negocio, empleado y rol desde el contexto Bearer.

El `negocioId` del token no reemplaza la validacion de pertenencia. Los futuros servicios deberan contrastar el negocio autenticado contra cada recurso recibido o consultado.

### CORS y arranque

Se permiten solamente `http://localhost:5173` y `http://127.0.0.1:5173` por defecto. Los origenes pueden configurarse con `CORS_ALLOWED_ORIGINS`, sin utilizar comodines. Se permite `Authorization`, `Content-Type` y los metodos necesarios para la API.

El script `scripts/start-dev.ps1` solicita de forma privada la contraseña de `agendix_dev` y `JWT_SECRET` Base64, limpia ambas variables mediante `finally` y no modifica permanentemente la politica de ejecucion. Puede iniciarse con:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\start-dev.ps1"
```

No se insertaron negocios ni usuarios de prueba y no se ejecutaron migraciones. Para una prueba real se requiere aprovisionar un negocio y un usuario con un hash BCrypt mediante un procedimiento autorizado; no se crean credenciales conocidas por defecto.

### Puntos de entrada Maven

El arranque normal utiliza explícitamente `com.agendix.AgendixApplication`:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=com.agendix.AgendixApplication"
```

El aprovisionamiento explícito utiliza la clase aislada
`com.agendix.seed.DevSeedApplication` mediante `scripts/seed-dev.ps1`:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.main-class=com.agendix.seed.DevSeedApplication"
```

El empaquetado predeterminado mantiene `com.agendix.AgendixApplication` como
clase principal del JAR ejecutable. El seed no se ejecuta automáticamente.

### Aprovisionamiento inicial de desarrollo

El aprovisionamiento inicial es una operación explícita y local mediante
`scripts/seed-dev.ps1`. No se ejecuta durante el arranque normal, no expone un
endpoint y requiere de forma explicita el perfil `dev-seed` junto con
`AGENDIX_SEED_ENABLED=true`. Usa una aplicacion de consola
dedicada (`com.agendix.seed.DevSeedApplication`) con `spring.jpa.hibernate.ddl-auto=validate`,
Flyway deshabilitado y una conexión exclusiva a `127.0.0.1:3306/agendix_db` con
`agendix_dev`.

El script solicita de forma privada la contraseña de MySQL y las contraseñas
de las dos cuentas de demostración. Las contraseñas deben ser diferentes,
tener entre 12 y 72 bytes, incluir mayúscula, minúscula, número y símbolo, y no
contener espacios. Se transforman solo temporalmente para el proceso hijo, no
se escriben en archivos ni argumentos, y se restauran las variables del proceso
al finalizar.

La operación es transaccional y se detiene antes de guardar si ya existe el
negocio `Barbería Distrito 21` o cualquiera de los correos objetivo. Nunca
sobrescribe registros ni contraseñas. Utiliza el `PasswordEncoder` común de la
aplicación con `BCryptPasswordEncoder` de costo 12 y persiste únicamente los
hashes. Creará únicamente el negocio, los usuarios
`admin@agendix.local` y `empleado@agendix.local`, y el empleado asociado al
segundo usuario; reutiliza los roles `ADMINISTRADOR` y `EMPLEADO` existentes.

Para ejecutarlo manualmente desde `backend/`:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\seed-dev.ps1"
```

No ejecutar este procedimiento desde automatizaciones ni proporcionar las
contraseñas por el chat. El proceso muestra únicamente un resumen no sensible.

### Mensaje de credenciales inválidas

El login transforma los fallos de autenticación en una respuesta 401 con el
mensaje genérico `El correo electrónico o la contraseña son incorrectos.`.
Esto evita revelar si el correo existe. El acceso a recursos protegidos sin
token conserva el mensaje independiente de sesión no autenticada emitido por
`RestAuthenticationEntryPoint`.

### Verificación del aprovisionamiento preparado

La suite automatizada posterior a esta preparación reporta 27 pruebas
ejecutadas, 27 exitosas, 0 fallidas y 0 omitidas. Incluye pruebas aisladas del
servicio de aprovisionamiento, prevención de conflictos, uso del codificador de
contraseñas y mensaje genérico de credenciales inválidas. No se conectó a
MySQL, no se ejecutó `seed-dev.ps1` y no se insertaron registros.

### Aislamiento de DevSeedApplication

El contexto normal usa `com.agendix.AgendixApplication` y excluye el paquete de
seed mediante un escaneo explícito de los paquetes productivos. Además,
`DevSeedServiceImpl` y `DevSeedConfiguration` requieren el perfil
`dev-seed`; `DevSeedConfiguration` requiere también
`AGENDIX_SEED_ENABLED=true`. Por tanto, el perfil `dev` normal no registra
`seedRunner`, no solicita credenciales de aprovisionamiento y no ejecuta el
servicio de seed.

El punto de entrada dedicado activa ambas condiciones desde `seed-dev.ps1` y
mantiene el contexto de aprovisionamiento separado del arranque normal.

### Pendientes B4.3

- Gestion administrativa de negocios, clientes, servicios, empleados y horarios.
- Servicios transaccionales de citas y disponibilidad.
- Controladores REST del dominio conforme a OpenAPI.
- Pruebas de integracion contra MySQL real.
- Definicion aprobada de refresh/revocacion de tokens si se requiere.

### Correccion de arranque B4.2: Jackson 3

El arranque real de Spring Boot 4.0.5 alcanzo la conexion a MySQL, Hibernate,
HikariCP, el `EntityManagerFactory` y los repositorios JPA, pero fallo al crear
`RestAccessDeniedHandler`. La causa fue que los handlers solicitaban el
`ObjectMapper` de Jackson 2 (`com.fasterxml.jackson.databind.ObjectMapper`),
mientras Spring Boot 4 autoconfigura el `JsonMapper` de Jackson 3.

Los handlers `RestAccessDeniedHandler` y `RestAuthenticationEntryPoint` ahora
reciben por inyeccion de constructor el `JsonMapper` autoconfigurado de
`tools.jackson.databind.json.JsonMapper`. No se agrego Jackson 2 ni se
modificaron las migraciones, la configuracion de MySQL o el formato de
`ErrorResponse`.

Se incorporaron pruebas de regresion con `@JsonTest` y los handlers reales para
verificar la inyeccion del mapper, la serializacion de `ErrorResponse` y las
respuestas JSON 401 y 403 sin informacion sensible. Estas pruebas son aisladas,
no usan H2 y no se conectan a MySQL. El arranque real mediante
`scripts/start-dev.ps1` queda pendiente de ser ejecutado manualmente por el
usuario con sus credenciales locales.

### Restablecimiento local de contrasenas de desarrollo

El restablecimiento se ejecuta de forma explicita mediante
`scripts/reset-passwords-dev.ps1`; no es un endpoint ni se ejecuta durante el
arranque normal. Requiere el perfil temporal `dev-password-reset` y la propiedad
`AGENDIX_PASSWORD_RESET_ENABLED=true`, por lo que no reutiliza el seed ni crea
otra aplicacion Spring Boot.

Desde `backend/`, el usuario debe ejecutar:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File ".\scripts\reset-passwords-dev.ps1"
```

El script solicita de forma privada la contrasena de `agendix_dev` y las dos
nuevas contrasenas. Usa `BCryptPasswordEncoder` con costo 12, valida por ID,
correo y negocio, y actualiza exclusivamente `password_hash` y `updated_at`
dentro de una transaccion. No muestra ni guarda contrasenas o hashes, no
transmite secretos como argumentos y limpia las variables temporales al terminar.
No debe ejecutarse hasta confirmar que los usuarios esperados son los IDs 1 y 2
del negocio 1.
