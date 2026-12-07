-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (Wire Core) - UNAH Choluteca
-- Archivo: 01_schema.sql
-- Motor: MySQL 8.0+ (InnoDB, utf8mb4, Modelo Normalizado 3FN / BCNF - 25 Tablas)
-- ============================================================================

DROP DATABASE IF EXISTS lab_unah_choluteca;
CREATE DATABASE lab_unah_choluteca
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lab_unah_choluteca;

-- ============================================================================
-- MÓDULO A: ESTRUCTURA ACADÉMICA, ÁREAS Y SEGURIDAD (6 TABLAS)
-- ============================================================================

-- 1. Catálogo de facultades / departamentos académicos
CREATE TABLE facultades (
    id_facultad INT AUTO_INCREMENT PRIMARY KEY,
    codigo_facultad VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_facultad_codigo UNIQUE (codigo_facultad),
    CONSTRAINT uq_facultad_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- 2. Catálogo de carreras universitarias (dependencia normalizada hacia facultades)
CREATE TABLE carreras (
    id_carrera INT AUTO_INCREMENT PRIMARY KEY,
    id_facultad INT NOT NULL,
    codigo_carrera VARCHAR(20) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    es_carrera_sistemas TINYINT(1) NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_carrera_codigo UNIQUE (codigo_carrera),
    CONSTRAINT uq_carrera_nombre UNIQUE (nombre),
    CONSTRAINT fk_carrera_facultad FOREIGN KEY (id_facultad)
        REFERENCES facultades (id_facultad)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 3. Catálogo de roles y privilegios del sistema (elimina redundancia en custodios)
CREATE TABLE roles_sistema (
    id_rol INT AUTO_INCREMENT PRIMARY KEY,
    codigo_rol VARCHAR(30) NOT NULL,
    nombre_rol VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    puede_operar TINYINT(1) NOT NULL DEFAULT 1,
    puede_override_bloqueo TINYINT(1) NOT NULL DEFAULT 0,
    alcance_global TINYINT(1) NOT NULL DEFAULT 0,
    CONSTRAINT uq_rol_codigo UNIQUE (codigo_rol)
) ENGINE=InnoDB;

-- 4. Áreas físicas / dependencias del laboratorio
CREATE TABLE areas_laboratorio (
    id_area INT AUTO_INCREMENT PRIMARY KEY,
    codigo_area VARCHAR(20) NOT NULL,
    nombre_area VARCHAR(120) NOT NULL,
    edificio VARCHAR(80) NULL,
    descripcion VARCHAR(255) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_area_codigo UNIQUE (codigo_area),
    CONSTRAINT uq_area_nombre UNIQUE (nombre_area)
) ENGINE=InnoDB;

-- 5. Personal autorizado / custodios (modelo descentralizado + jefatura + auditoría)
CREATE TABLE custodios (
    id_custodio INT AUTO_INCREMENT PRIMARY KEY,
    codigo_empleado VARCHAR(30) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    cargo VARCHAR(100) NOT NULL,
    id_area INT NOT NULL,
    id_rol INT NOT NULL,
    correo VARCHAR(120) NULL,
    usuario_login VARCHAR(60) NOT NULL,
    password_hash CHAR(64) NOT NULL,
    password_salt CHAR(32) NOT NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_custodio_codigo UNIQUE (codigo_empleado),
    CONSTRAINT uq_custodio_login UNIQUE (usuario_login),
    CONSTRAINT fk_custodio_area FOREIGN KEY (id_area)
        REFERENCES areas_laboratorio (id_area)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_custodio_rol FOREIGN KEY (id_rol)
        REFERENCES roles_sistema (id_rol)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 6. Usuarios internos solicitantes (Estudiantes con No. Cuenta UNAH y Docentes con Código Empleado)
CREATE TABLE usuarios_solicitantes (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    tipo_usuario ENUM('ESTUDIANTE', 'DOCENTE') NOT NULL,
    identificador_institucional VARCHAR(30) NOT NULL,
    nombre_completo VARCHAR(120) NOT NULL,
    id_carrera INT NULL,
    correo VARCHAR(120) NULL,
    telefono VARCHAR(30) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_identificador UNIQUE (identificador_institucional),
    CONSTRAINT uq_usuario_correo UNIQUE (correo),
    CONSTRAINT fk_usuario_carrera FOREIGN KEY (id_carrera)
        REFERENCES carreras (id_carrera)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_usuario_tipo (tipo_usuario),
    INDEX idx_usuario_nombre (nombre_completo)
) ENGINE=InnoDB;

-- ============================================================================
-- MÓDULO B: CATÁLOGOS TÉCNICOS, UBICACIONES, INVENTARIO Y MULTIMEDIA (9 TABLAS)
-- ============================================================================

-- 7. Categorías de recursos del laboratorio
CREATE TABLE categorias_recurso (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    descripcion VARCHAR(255) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_categoria_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- 8. Fabricantes y marcas de hardware / equipos
CREATE TABLE fabricantes (
    id_fabricante INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    pais_origen VARCHAR(60) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_fabricante_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- 9. Ubicaciones físicas específicas dentro de cada área de laboratorio
CREATE TABLE ubicaciones_fisicas (
    id_ubicacion INT AUTO_INCREMENT PRIMARY KEY,
    id_area INT NOT NULL,
    codigo_ubicacion VARCHAR(30) NOT NULL,
    nombre_ubicacion VARCHAR(120) NOT NULL,
    tipo_espacio VARCHAR(50) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_ubicacion_codigo UNIQUE (codigo_ubicacion),
    CONSTRAINT uq_ubicacion_nombre UNIQUE (nombre_ubicacion),
    CONSTRAINT fk_ubicacion_area FOREIGN KEY (id_area)
        REFERENCES areas_laboratorio (id_area)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 10. Catálogo normalizado de estados físicos de conservación
CREATE TABLE estados_fisicos (
    id_estado_fisico INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(20) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    nivel_deterioro TINYINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_estado_fisico_codigo UNIQUE (codigo)
) ENGINE=InnoDB;

-- 11. Catálogo normalizado de estados operativos del inventario
CREATE TABLE estados_operativos (
    id_estado_operativo INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(60) NOT NULL,
    permite_prestamo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_estado_operativo_codigo UNIQUE (codigo)
) ENGINE=InnoDB;

-- 12. Inventario maestro de recursos (equipos, kits, sensores, pantallas, mobiliario)
CREATE TABLE recursos (
    id_recurso INT AUTO_INCREMENT PRIMARY KEY,
    numero_inventario VARCHAR(50) NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    modelo VARCHAR(80) NULL,
    descripcion VARCHAR(500) NULL,
    id_categoria INT NOT NULL,
    id_fabricante INT NULL,
    id_custodio INT NOT NULL,
    id_ubicacion INT NULL,
    es_kit TINYINT(1) NOT NULL DEFAULT 0,
    cantidad_total INT NOT NULL DEFAULT 1,
    cantidad_disponible INT NOT NULL DEFAULT 1,
    id_estado_fisico INT NOT NULL,
    id_estado_operativo INT NOT NULL,
    fecha_adquisicion DATE NULL,
    vida_util_meses INT NULL,
    observaciones_fisicas VARCHAR(500) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_recurso_inventario UNIQUE (numero_inventario),
    CONSTRAINT fk_recurso_categoria FOREIGN KEY (id_categoria)
        REFERENCES categorias_recurso (id_categoria)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_recurso_fabricante FOREIGN KEY (id_fabricante)
        REFERENCES fabricantes (id_fabricante)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_recurso_custodio FOREIGN KEY (id_custodio)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_recurso_ubicacion FOREIGN KEY (id_ubicacion)
        REFERENCES ubicaciones_fisicas (id_ubicacion)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_recurso_estado_fisico FOREIGN KEY (id_estado_fisico)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_recurso_estado_operativo FOREIGN KEY (id_estado_operativo)
        REFERENCES estados_operativos (id_estado_operativo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_recurso_cantidades CHECK (
        cantidad_total >= 1
        AND cantidad_disponible >= 0
        AND cantidad_disponible <= cantidad_total
    ),
    CONSTRAINT chk_recurso_vida_util CHECK (vida_util_meses IS NULL OR vida_util_meses > 0),
    INDEX idx_recurso_custodio (id_custodio),
    INDEX idx_recurso_estado_op (id_estado_operativo),
    INDEX idx_recurso_nombre (nombre)
) ENGINE=InnoDB;

-- 13. Galería multimedia normalizada (elimina dependencia multivaluada y soporta múltiples fotos por equipo)
CREATE TABLE recurso_imagenes (
    id_imagen INT AUTO_INCREMENT PRIMARY KEY,
    id_recurso INT NOT NULL,
    ruta_archivo VARCHAR(260) NOT NULL,
    titulo VARCHAR(120) NULL,
    es_principal TINYINT(1) NOT NULL DEFAULT 1,
    orden_visual TINYINT NOT NULL DEFAULT 1,
    id_custodio_subio INT NULL,
    fecha_registro TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rec_img_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_rec_img_custodio FOREIGN KEY (id_custodio_subio)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    INDEX idx_rec_img_principal (id_recurso, es_principal, orden_visual)
) ENGINE=InnoDB;

-- 14. Catálogo maestro de accesorios y herramientas reutilizables entre kits
CREATE TABLE catalogo_accesorios (
    id_accesorio INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(120) NOT NULL,
    tipo_accesorio VARCHAR(60) NULL,
    es_consumible TINYINT(1) NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_accesorio_nombre UNIQUE (nombre)
) ENGINE=InnoDB;

-- 15. Relación M:N normalizada entre kits (recursos) y accesorios incluidos
CREATE TABLE kit_componentes (
    id_componente INT AUTO_INCREMENT PRIMARY KEY,
    id_recurso INT NOT NULL,
    id_accesorio INT NOT NULL,
    cantidad_incluida INT NOT NULL DEFAULT 1,
    observaciones VARCHAR(255) NULL,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT uq_kit_recurso_accesorio UNIQUE (id_recurso, id_accesorio),
    CONSTRAINT fk_kit_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_kit_accesorio FOREIGN KEY (id_accesorio)
        REFERENCES catalogo_accesorios (id_accesorio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_kit_cantidad CHECK (cantidad_incluida >= 1)
) ENGINE=InnoDB;

-- ============================================================================
-- MÓDULO C: POLÍTICAS Y TRANSACCIONES DE PRÉSTAMO (3 TABLAS)
-- ============================================================================

-- 16. Reglas operativas parametrizadas por categoría de recurso
CREATE TABLE politicas_prestamo (
    id_politica INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    horas_maximas_estandar INT NOT NULL DEFAULT 24,
    permite_excepcion_multidia TINYINT(1) NOT NULL DEFAULT 1,
    requiere_verificacion_accesorios TINYINT(1) NOT NULL DEFAULT 1,
    observaciones VARCHAR(255) NULL,
    CONSTRAINT uq_politica_categoria UNIQUE (id_categoria),
    CONSTRAINT fk_politica_categoria FOREIGN KEY (id_categoria)
        REFERENCES categorias_recurso (id_categoria)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT chk_politica_horas CHECK (horas_maximas_estandar >= 1)
) ENGINE=InnoDB;

-- 17. Encabezado de préstamos (multi-ítem, por horas o excepción multi-día, con respaldo docente)
CREATE TABLE prestamos (
    id_prestamo INT AUTO_INCREMENT PRIMARY KEY,
    codigo_prestamo VARCHAR(30) NOT NULL,
    id_solicitante INT NOT NULL,
    id_docente_responsable INT NULL,
    id_custodio_autoriza INT NOT NULL,
    fecha_hora_salida DATETIME NOT NULL,
    fecha_hora_limite DATETIME NOT NULL,
    fecha_hora_devolucion_real DATETIME NULL,
    es_excepcion_multidia TINYINT(1) NOT NULL DEFAULT 0,
    justificacion_excepcion VARCHAR(300) NULL,
    proposito VARCHAR(255) NOT NULL,
    estado_prestamo ENUM('ACTIVO', 'DEVUELTO', 'DEVUELTO_CON_INCIDENCIA', 'VENCIDO', 'CANCELADO') NOT NULL DEFAULT 'ACTIVO',
    observaciones_generales VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_prestamo_codigo UNIQUE (codigo_prestamo),
    CONSTRAINT fk_prestamo_solicitante FOREIGN KEY (id_solicitante)
        REFERENCES usuarios_solicitantes (id_usuario)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_prestamo_docente FOREIGN KEY (id_docente_responsable)
        REFERENCES usuarios_solicitantes (id_usuario)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_prestamo_custodio FOREIGN KEY (id_custodio_autoriza)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_prestamo_fechas CHECK (fecha_hora_limite > fecha_hora_salida),
    INDEX idx_prestamo_estado (estado_prestamo),
    INDEX idx_prestamo_limite (fecha_hora_limite),
    INDEX idx_prestamo_solicitante (id_solicitante)
) ENGINE=InnoDB;

-- 18. Detalle de ítems prestados con verificación física previa (entrega) y posterior (devolución)
CREATE TABLE detalle_prestamo (
    id_detalle INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NOT NULL,
    id_recurso INT NOT NULL,
    cantidad_prestada INT NOT NULL,
    cantidad_devuelta INT NOT NULL DEFAULT 0,
    id_estado_fisico_entrega INT NOT NULL,
    accesorios_verificados_entrega TINYINT(1) NOT NULL DEFAULT 1,
    observaciones_entrega VARCHAR(500) NULL,
    id_estado_fisico_devolucion INT NULL,
    accesorios_verificados_devolucion TINYINT(1) NULL,
    observaciones_devolucion VARCHAR(500) NULL,
    devuelto TINYINT(1) NOT NULL DEFAULT 0,
    fecha_devolucion_item DATETIME NULL,
    CONSTRAINT uq_detalle_prestamo_recurso UNIQUE (id_prestamo, id_recurso),
    CONSTRAINT fk_detalle_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos (id_prestamo)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_estado_entrega FOREIGN KEY (id_estado_fisico_entrega)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_detalle_estado_devolucion FOREIGN KEY (id_estado_fisico_devolucion)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_detalle_cantidades CHECK (
        cantidad_prestada >= 1
        AND cantidad_devuelta >= 0
        AND cantidad_devuelta <= cantidad_prestada
    )
) ENGINE=InnoDB;

-- ============================================================================
-- MÓDULO D: INCIDENCIAS, MANTENIMIENTO, TRAZABILIDAD Y AUDITORÍAS (7 TABLAS)
-- ============================================================================

-- 19. Catálogo tipificado de incidencias y regla de bloqueo automático
CREATE TABLE tipos_incidencia (
    id_tipo_incidencia INT AUTO_INCREMENT PRIMARY KEY,
    codigo VARCHAR(30) NOT NULL,
    nombre VARCHAR(80) NOT NULL,
    bloquea_prestamos TINYINT(1) NOT NULL DEFAULT 1,
    descripcion VARCHAR(255) NULL,
    CONSTRAINT uq_tipo_incidencia_codigo UNIQUE (codigo)
) ENGINE=InnoDB;

-- 20. Incidencias reportadas (manuales o automáticas durante devoluciones)
CREATE TABLE incidencias (
    id_incidencia INT AUTO_INCREMENT PRIMARY KEY,
    id_prestamo INT NULL,
    id_detalle_prestamo INT NULL,
    id_recurso INT NOT NULL,
    id_responsable_usuario INT NULL,
    id_custodio_registra INT NOT NULL,
    id_tipo_incidencia INT NOT NULL,
    severidad ENUM('LEVE', 'MODERADA', 'GRAVE') NOT NULL DEFAULT 'MODERADA',
    descripcion VARCHAR(500) NOT NULL,
    accion_inventario ENUM('NINGUNA', 'ENVIAR_REPARACION', 'DAR_DE_BAJA') NOT NULL DEFAULT 'NINGUNA',
    resolucion_requerida ENUM('NINGUNA', 'REPOSICION', 'PAGO', 'REPARACION_INTERNA') NOT NULL DEFAULT 'NINGUNA',
    monto_estimado DECIMAL(10, 2) NULL,
    estado_incidencia ENUM('ABIERTA', 'EN_SEGUIMIENTO', 'RESUELTA') NOT NULL DEFAULT 'ABIERTA',
    fecha_reporte DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_resolucion DATETIME NULL,
    observaciones_resolucion VARCHAR(500) NULL,
    CONSTRAINT fk_incidencia_prestamo FOREIGN KEY (id_prestamo)
        REFERENCES prestamos (id_prestamo)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_incidencia_detalle FOREIGN KEY (id_detalle_prestamo)
        REFERENCES detalle_prestamo (id_detalle)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_incidencia_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_responsable FOREIGN KEY (id_responsable_usuario)
        REFERENCES usuarios_solicitantes (id_usuario)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_incidencia_custodio FOREIGN KEY (id_custodio_registra)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_incidencia_tipo FOREIGN KEY (id_tipo_incidencia)
        REFERENCES tipos_incidencia (id_tipo_incidencia)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_incidencia_monto CHECK (monto_estimado IS NULL OR monto_estimado >= 0),
    INDEX idx_incidencia_estado (estado_incidencia),
    INDEX idx_incidencia_tipo (id_tipo_incidencia),
    INDEX idx_incidencia_responsable (id_responsable_usuario)
) ENGINE=InnoDB;

-- 21. Bitácora cronológica de seguimiento y resoluciones de cada incidencia
CREATE TABLE seguimiento_incidencias (
    id_seguimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_incidencia INT NOT NULL,
    id_custodio INT NOT NULL,
    estado_anterior VARCHAR(30) NULL,
    estado_nuevo VARCHAR(30) NOT NULL,
    comentario VARCHAR(500) NOT NULL,
    monto_registrado DECIMAL(10, 2) NULL,
    fecha_evento DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_seg_inc_incidencia FOREIGN KEY (id_incidencia)
        REFERENCES incidencias (id_incidencia)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_seg_inc_custodio FOREIGN KEY (id_custodio)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    INDEX idx_seg_inc_fecha (id_incidencia, fecha_evento)
) ENGINE=InnoDB;

-- 22. Órdenes de mantenimiento preventivo / correctivo de equipos del laboratorio
CREATE TABLE mantenimientos_recurso (
    id_mantenimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_recurso INT NOT NULL,
    id_incidencia INT NULL,
    id_custodio_responsable INT NOT NULL,
    tipo_mantenimiento ENUM('PREVENTIVO', 'CORRECTIVO', 'CALIBRACION') NOT NULL DEFAULT 'CORRECTIVO',
    estado_mantenimiento ENUM('PROGRAMADO', 'EN_PROCESO', 'COMPLETADO', 'CANCELADO') NOT NULL DEFAULT 'EN_PROCESO',
    fecha_ingreso DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fecha_egreso DATETIME NULL,
    diagnostico VARCHAR(500) NOT NULL,
    trabajo_realizado VARCHAR(500) NULL,
    costo_reparacion DECIMAL(10, 2) NULL,
    CONSTRAINT fk_mant_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_mant_incidencia FOREIGN KEY (id_incidencia)
        REFERENCES incidencias (id_incidencia)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_mant_custodio FOREIGN KEY (id_custodio_responsable)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_mant_costo CHECK (costo_reparacion IS NULL OR costo_reparacion >= 0),
    INDEX idx_mant_recurso_estado (id_recurso, estado_mantenimiento)
) ENGINE=InnoDB;

-- 23. Bitácora histórica de estado físico/operativo y vida útil de cada recurso
CREATE TABLE historial_estado_recurso (
    id_historial INT AUTO_INCREMENT PRIMARY KEY,
    id_recurso INT NOT NULL,
    id_estado_operativo_anterior INT NULL,
    id_estado_operativo_nuevo INT NOT NULL,
    id_estado_fisico_anterior INT NULL,
    id_estado_fisico_nuevo INT NOT NULL,
    motivo VARCHAR(300) NOT NULL,
    id_custodio INT NULL,
    fecha_cambio DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_historial_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_historial_op_ant FOREIGN KEY (id_estado_operativo_anterior)
        REFERENCES estados_operativos (id_estado_operativo)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_historial_op_nvo FOREIGN KEY (id_estado_operativo_nuevo)
        REFERENCES estados_operativos (id_estado_operativo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_historial_fis_ant FOREIGN KEY (id_estado_fisico_anterior)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    CONSTRAINT fk_historial_fis_nvo FOREIGN KEY (id_estado_fisico_nuevo)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_historial_custodio FOREIGN KEY (id_custodio)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE SET NULL,
    INDEX idx_historial_recurso_fecha (id_recurso, fecha_cambio)
) ENGINE=InnoDB;

-- 24. Encabezado de auditorías y levantamientos físicos (local / comisión Tegucigalpa)
CREATE TABLE auditorias_inventario (
    id_auditoria INT AUTO_INCREMENT PRIMARY KEY,
    codigo_auditoria VARCHAR(30) NOT NULL,
    fecha_auditoria DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    auditor_nombre VARCHAR(120) NOT NULL,
    origen_comision VARCHAR(120) NOT NULL,
    id_custodio_responsable INT NULL,
    total_recursos_verificados INT NOT NULL DEFAULT 0,
    total_con_novedades INT NOT NULL DEFAULT 0,
    observaciones VARCHAR(500) NULL,
    CONSTRAINT uq_auditoria_codigo UNIQUE (codigo_auditoria),
    CONSTRAINT fk_auditoria_custodio FOREIGN KEY (id_custodio_responsable)
        REFERENCES custodios (id_custodio)
        ON UPDATE CASCADE
        ON DELETE SET NULL
) ENGINE=InnoDB;

-- 25. Detalle normalizado recurso por recurso verificado en cada levantamiento de auditoría
CREATE TABLE detalle_auditoria_inventario (
    id_detalle_auditoria INT AUTO_INCREMENT PRIMARY KEY,
    id_auditoria INT NOT NULL,
    id_recurso INT NOT NULL,
    id_estado_fisico_verificado INT NOT NULL,
    id_estado_operativo_verificado INT NOT NULL,
    ubicacion_verificada VARCHAR(120) NULL,
    con_novedad TINYINT(1) NOT NULL DEFAULT 0,
    observacion_hallazgo VARCHAR(300) NULL,
    CONSTRAINT uq_det_aud_recurso UNIQUE (id_auditoria, id_recurso),
    CONSTRAINT fk_det_aud_auditoria FOREIGN KEY (id_auditoria)
        REFERENCES auditorias_inventario (id_auditoria)
        ON UPDATE CASCADE
        ON DELETE CASCADE,
    CONSTRAINT fk_det_aud_recurso FOREIGN KEY (id_recurso)
        REFERENCES recursos (id_recurso)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_det_aud_fisico FOREIGN KEY (id_estado_fisico_verificado)
        REFERENCES estados_fisicos (id_estado_fisico)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_det_aud_operativo FOREIGN KEY (id_estado_operativo_verificado)
        REFERENCES estados_operativos (id_estado_operativo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) ENGINE=InnoDB;
