-- Agendix - esquema inicial del modelo relacional.
-- La aplicacion administrara created_at y updated_at.

CREATE TABLE roles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(30) NOT NULL,
    CONSTRAINT pk_roles PRIMARY KEY (id),
    CONSTRAINT uq_roles_nombre UNIQUE (nombre),
    CONSTRAINT chk_roles_nombre CHECK (nombre IN ('ADMINISTRADOR', 'EMPLEADO'))
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE negocios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(150) NOT NULL,
    telefono VARCHAR(25) NULL,
    direccion VARCHAR(255) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_negocios PRIMARY KEY (id)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE usuarios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    rol_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_usuarios PRIMARY KEY (id),
    CONSTRAINT uq_usuarios_email UNIQUE (email),
    CONSTRAINT fk_usuarios_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_usuarios_rol FOREIGN KEY (rol_id) REFERENCES roles (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_usuarios_negocio_activo (negocio_id, activo)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE clientes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    nombre VARCHAR(150) NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    email VARCHAR(150) NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (id),
    CONSTRAINT uq_clientes_negocio_telefono UNIQUE (negocio_id, telefono),
    CONSTRAINT fk_clientes_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_clientes_negocio_nombre (negocio_id, nombre)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE servicios (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT NULL,
    duracion_minutos INT NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_servicios PRIMARY KEY (id),
    CONSTRAINT chk_servicios_duracion_positiva CHECK (duracion_minutos > 0),
    CONSTRAINT chk_servicios_precio_no_negativo CHECK (precio >= 0),
    CONSTRAINT fk_servicios_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_servicios_negocio_activo (negocio_id, activo)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE empleados (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    usuario_id BIGINT NULL,
    nombre VARCHAR(120) NOT NULL,
    telefono VARCHAR(25) NULL,
    cargo VARCHAR(100) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_empleados PRIMARY KEY (id),
    CONSTRAINT uq_empleados_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_empleados_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_empleados_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_empleados_negocio_activo (negocio_id, activo)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE empleado_servicio (
    empleado_id BIGINT NOT NULL,
    servicio_id BIGINT NOT NULL,
    CONSTRAINT pk_empleado_servicio PRIMARY KEY (empleado_id, servicio_id),
    CONSTRAINT fk_empleado_servicio_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_empleado_servicio_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_empleado_servicio_servicio (servicio_id, empleado_id)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE horarios_negocio (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    dia_semana TINYINT NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    CONSTRAINT pk_horarios_negocio PRIMARY KEY (id),
    CONSTRAINT uq_horarios_negocio_dia UNIQUE (negocio_id, dia_semana),
    CONSTRAINT chk_horarios_negocio_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_horarios_negocio_intervalo CHECK (hora_inicio < hora_fin),
    CONSTRAINT fk_horarios_negocio_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE horarios_empleado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    empleado_id BIGINT NOT NULL,
    dia_semana TINYINT NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    CONSTRAINT pk_horarios_empleado PRIMARY KEY (id),
    CONSTRAINT uq_horarios_empleado_dia UNIQUE (empleado_id, dia_semana),
    CONSTRAINT chk_horarios_empleado_dia CHECK (dia_semana BETWEEN 1 AND 7),
    CONSTRAINT chk_horarios_empleado_intervalo CHECK (hora_inicio < hora_fin),
    CONSTRAINT fk_horarios_empleado_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE descansos_empleado (
    id BIGINT NOT NULL AUTO_INCREMENT,
    horario_empleado_id BIGINT NOT NULL,
    hora_inicio TIME NOT NULL,
    hora_fin TIME NOT NULL,
    CONSTRAINT pk_descansos_empleado PRIMARY KEY (id),
    CONSTRAINT chk_descansos_intervalo CHECK (hora_inicio < hora_fin),
    CONSTRAINT fk_descansos_horario_empleado FOREIGN KEY (horario_empleado_id) REFERENCES horarios_empleado (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_descansos_jornada_intervalo (horario_empleado_id, hora_inicio, hora_fin)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE bloqueos_disponibilidad (
    id BIGINT NOT NULL AUTO_INCREMENT,
    empleado_id BIGINT NOT NULL,
    creado_por BIGINT NOT NULL,
    inicio DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    motivo VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT pk_bloqueos_disponibilidad PRIMARY KEY (id),
    CONSTRAINT chk_bloqueos_intervalo CHECK (inicio < fin),
    CONSTRAINT fk_bloqueos_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_bloqueos_creado_por FOREIGN KEY (creado_por) REFERENCES usuarios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_bloqueos_empleado_intervalo (empleado_id, inicio, fin)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE citas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    negocio_id BIGINT NOT NULL,
    cliente_id BIGINT NOT NULL,
    empleado_id BIGINT NOT NULL,
    servicio_id BIGINT NOT NULL,
    creado_por BIGINT NOT NULL,
    inicio DATETIME NOT NULL,
    fin DATETIME NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    observaciones TEXT NULL,
    precio_servicio DECIMAL(12,2) NOT NULL,
    duracion_minutos INT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT pk_citas PRIMARY KEY (id),
    CONSTRAINT chk_citas_intervalo CHECK (inicio < fin),
    CONSTRAINT chk_citas_precio CHECK (precio_servicio >= 0),
    CONSTRAINT chk_citas_duracion CHECK (duracion_minutos > 0),
    CONSTRAINT chk_citas_estado CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA')),
    CONSTRAINT fk_citas_negocio FOREIGN KEY (negocio_id) REFERENCES negocios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_empleado FOREIGN KEY (empleado_id) REFERENCES empleados (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_citas_creado_por FOREIGN KEY (creado_por) REFERENCES usuarios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_citas_negocio_inicio (negocio_id, inicio),
    INDEX idx_citas_empleado_intervalo (empleado_id, estado, inicio, fin),
    INDEX idx_citas_cliente_inicio (cliente_id, inicio),
    INDEX idx_citas_negocio_estado_inicio (negocio_id, estado, inicio)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE historial_citas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cita_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    tipo_evento VARCHAR(20) NOT NULL,
    estado_anterior VARCHAR(20) NULL,
    estado_nuevo VARCHAR(20) NULL,
    inicio_anterior DATETIME NULL,
    fin_anterior DATETIME NULL,
    inicio_nuevo DATETIME NULL,
    fin_nuevo DATETIME NULL,
    motivo VARCHAR(255) NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT pk_historial_citas PRIMARY KEY (id),
    CONSTRAINT chk_historial_tipo_evento CHECK (tipo_evento IN ('CREACION', 'REPROGRAMACION', 'CANCELACION', 'CONFIRMACION', 'FINALIZACION')),
    CONSTRAINT chk_historial_estado_anterior CHECK (estado_anterior IS NULL OR estado_anterior IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA')),
    CONSTRAINT chk_historial_estado_nuevo CHECK (estado_nuevo IS NULL OR estado_nuevo IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA', 'COMPLETADA')),
    CONSTRAINT fk_historial_cita FOREIGN KEY (cita_id) REFERENCES citas (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT fk_historial_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    INDEX idx_historial_cita_fecha (cita_id, created_at)
) ENGINE=InnoDB DEFAULT CHARACTER SET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
