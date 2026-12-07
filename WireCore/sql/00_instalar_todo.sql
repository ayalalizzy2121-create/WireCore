-- ============================================================================
-- WireCore - UNAH Choluteca (Modo Encargado Único Ph.D. Wilson + Estudiantes)
-- Incluye: 25 tablas normalizadas (3FN/BCNF), 5 vistas, 3 triggers, 30 SPs y datos semilla
-- ============================================================================

-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (WireCore) - UNAH Choluteca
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


-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (Wire Core) - UNAH Choluteca
-- Archivo: 02_views_and_triggers.sql
-- Vistas de consulta (5) y triggers de integridad de negocio (3)
-- ============================================================================

USE lab_unah_choluteca;

-- 1. Vista consolidada del inventario con categoría, fabricante, área, ubicación y foto principal
CREATE OR REPLACE VIEW vw_inventario_completo AS
SELECT
    r.id_recurso,
    r.numero_inventario,
    r.nombre,
    r.modelo,
    r.descripcion,
    r.id_categoria,
    cat.nombre AS categoria_nombre,
    r.id_fabricante,
    fab.nombre AS fabricante_nombre,
    r.id_custodio,
    cus.nombre_completo AS custodio_nombre,
    ar.nombre_area AS custodio_area,
    r.es_kit,
    r.cantidad_total,
    r.cantidad_disponible,
    ef.codigo AS estado_fisico,
    eo.codigo AS estado_operativo,
    ub.nombre_ubicacion AS ubicacion,
    r.fecha_adquisicion,
    r.vida_util_meses,
    CASE
        WHEN r.fecha_adquisicion IS NULL THEN NULL
        ELSE TIMESTAMPDIFF(MONTH, r.fecha_adquisicion, CURDATE())
    END AS meses_uso_actual,
    r.observaciones_fisicas,
    (
        SELECT ri.ruta_archivo
        FROM recurso_imagenes ri
        WHERE ri.id_recurso = r.id_recurso
          AND ri.es_principal = 1
        ORDER BY ri.orden_visual ASC, ri.id_imagen ASC
        LIMIT 1
    ) AS imagen_ruta,
    r.activo,
    (SELECT COUNT(*) FROM kit_componentes kc WHERE kc.id_recurso = r.id_recurso AND kc.activo = 1) AS cantidad_componentes_kit
FROM recursos r
INNER JOIN categorias_recurso cat ON cat.id_categoria = r.id_categoria
INNER JOIN custodios cus ON cus.id_custodio = r.id_custodio
INNER JOIN areas_laboratorio ar ON ar.id_area = cus.id_area
INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = r.id_estado_fisico
INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
LEFT JOIN fabricantes fab ON fab.id_fabricante = r.id_fabricante
LEFT JOIN ubicaciones_fisicas ub ON ub.id_ubicacion = r.id_ubicacion;

-- 2. Vista en tiempo real: ¿quién tiene cada recurso prestado y cuándo vence?
CREATE OR REPLACE VIEW vw_prestamos_activos_detalle AS
SELECT
    p.id_prestamo,
    p.codigo_prestamo,
    p.estado_prestamo,
    p.fecha_hora_salida,
    p.fecha_hora_limite,
    CASE
        WHEN p.estado_prestamo IN ('ACTIVO', 'VENCIDO') AND NOW() > p.fecha_hora_limite THEN 1
        ELSE 0
    END AS esta_vencido,
    TIMESTAMPDIFF(MINUTE, p.fecha_hora_limite, NOW()) AS minutos_retraso,
    sol.id_usuario AS id_solicitante,
    sol.tipo_usuario AS solicitante_tipo,
    sol.identificador_institucional AS solicitante_identificador,
    sol.nombre_completo AS solicitante_nombre,
    IFNULL(car.nombre, 'Docente / Planta') AS solicitante_carrera,
    doc.id_usuario AS id_docente_responsable,
    doc.nombre_completo AS docente_responsable_nombre,
    doc.identificador_institucional AS docente_responsable_codigo,
    cus.id_custodio AS id_custodio_autoriza,
    cus.nombre_completo AS custodio_autoriza_nombre,
    dp.id_detalle,
    dp.id_recurso,
    r.numero_inventario,
    r.nombre AS recurso_nombre,
    cat.nombre AS categoria_nombre,
    r.id_custodio AS id_custodio_recurso,
    cus_rec.nombre_completo AS custodio_recurso_nombre,
    dp.cantidad_prestada,
    dp.cantidad_devuelta,
    ef_ent.codigo AS estado_fisico_entrega,
    dp.observaciones_entrega,
    dp.devuelto
FROM prestamos p
INNER JOIN detalle_prestamo dp ON dp.id_prestamo = p.id_prestamo
INNER JOIN estados_fisicos ef_ent ON ef_ent.id_estado_fisico = dp.id_estado_fisico_entrega
INNER JOIN recursos r ON r.id_recurso = dp.id_recurso
INNER JOIN categorias_recurso cat ON cat.id_categoria = r.id_categoria
INNER JOIN custodios cus_rec ON cus_rec.id_custodio = r.id_custodio
INNER JOIN usuarios_solicitantes sol ON sol.id_usuario = p.id_solicitante
LEFT JOIN carreras car ON car.id_carrera = sol.id_carrera
LEFT JOIN usuarios_solicitantes doc ON doc.id_usuario = p.id_docente_responsable
INNER JOIN custodios cus ON cus.id_custodio = p.id_custodio_autoriza
WHERE p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

-- 3. Vista consolidada de incidencias con tipos normalizados y correos de notificación
CREATE OR REPLACE VIEW vw_incidencias_detalle AS
SELECT
    i.id_incidencia,
    i.id_prestamo,
    p.codigo_prestamo,
    i.id_detalle_prestamo,
    i.id_recurso,
    r.numero_inventario,
    r.nombre AS recurso_nombre,
    r.id_custodio AS id_custodio_recurso,
    i.id_responsable_usuario,
    u.identificador_institucional AS responsable_identificador,
    u.nombre_completo AS responsable_nombre,
    u.tipo_usuario AS responsable_tipo,
    u.correo AS responsable_correo,
    i.id_custodio_registra,
    c.nombre_completo AS custodio_registra_nombre,
    ti.codigo AS tipo_incidencia,
    ti.nombre AS tipo_incidencia_nombre,
    i.severidad,
    i.descripcion,
    i.accion_inventario,
    i.resolucion_requerida,
    i.monto_estimado,
    i.estado_incidencia,
    i.fecha_reporte,
    i.fecha_resolucion,
    i.observaciones_resolucion
FROM incidencias i
INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
INNER JOIN recursos r ON r.id_recurso = i.id_recurso
INNER JOIN custodios c ON c.id_custodio = i.id_custodio_registra
LEFT JOIN prestamos p ON p.id_prestamo = i.id_prestamo
LEFT JOIN usuarios_solicitantes u ON u.id_usuario = i.id_responsable_usuario;

-- 4. Vista analítica de mantenimientos técnicos por recurso
CREATE OR REPLACE VIEW vw_mantenimientos_detalle AS
SELECT
    m.id_mantenimiento,
    m.id_recurso,
    r.numero_inventario,
    r.nombre AS recurso_nombre,
    m.id_incidencia,
    c.nombre_completo AS custodio_responsable,
    m.tipo_mantenimiento,
    m.estado_mantenimiento,
    m.fecha_ingreso,
    m.fecha_egreso,
    m.diagnostico,
    m.trabajo_realizado,
    m.costo_reparacion
FROM mantenimientos_recurso m
INNER JOIN recursos r ON r.id_recurso = m.id_recurso
INNER JOIN custodios c ON c.id_custodio = m.id_custodio_responsable;

-- 5. Vista analítica de levantamientos y hallazgos de auditoría
CREATE OR REPLACE VIEW vw_auditorias_detalle_completo AS
SELECT
    a.id_auditoria,
    a.codigo_auditoria,
    a.fecha_auditoria,
    a.auditor_nombre,
    a.origen_comision,
    r.numero_inventario,
    r.nombre AS recurso_nombre,
    ef.codigo AS estado_fisico_verificado,
    eo.codigo AS estado_operativo_verificado,
    da.ubicacion_verificada,
    da.con_novedad,
    da.observacion_hallazgo
FROM detalle_auditoria_inventario da
INNER JOIN auditorias_inventario a ON a.id_auditoria = da.id_auditoria
INNER JOIN recursos r ON r.id_recurso = da.id_recurso
INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = da.id_estado_fisico_verificado
INNER JOIN estados_operativos eo ON eo.id_estado_operativo = da.id_estado_operativo_verificado;

DELIMITER $$

-- Trigger 1: valida antes de insertar solicitante (estudiantes deben tener carrera)
DROP TRIGGER IF EXISTS trg_usuario_validar_insert $$
CREATE TRIGGER trg_usuario_validar_insert
BEFORE INSERT ON usuarios_solicitantes
FOR EACH ROW
BEGIN
    IF NEW.tipo_usuario = 'ESTUDIANTE' AND NEW.id_carrera IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un estudiante debe tener una carrera universitaria asignada.';
    END IF;
    IF IFNULL(TRIM(NEW.identificador_institucional), '') = '' OR IFNULL(TRIM(NEW.nombre_completo), '') = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El identificador institucional y nombre completo son obligatorios.';
    END IF;
END $$

-- Trigger 2: valida antes de actualizar solicitante
DROP TRIGGER IF EXISTS trg_usuario_validar_update $$
CREATE TRIGGER trg_usuario_validar_update
BEFORE UPDATE ON usuarios_solicitantes
FOR EACH ROW
BEGIN
    IF NEW.tipo_usuario = 'ESTUDIANTE' AND NEW.id_carrera IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Un estudiante debe tener una carrera universitaria asignada.';
    END IF;
    IF IFNULL(TRIM(NEW.identificador_institucional), '') = '' OR IFNULL(TRIM(NEW.nombre_completo), '') = '' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'El identificador institucional y nombre completo son obligatorios.';
    END IF;
END $$

-- Trigger 3: registra automáticamente el alta inicial del recurso en el historial normalizado
DROP TRIGGER IF EXISTS trg_recurso_after_insert $$
CREATE TRIGGER trg_recurso_after_insert
AFTER INSERT ON recursos
FOR EACH ROW
BEGIN
    INSERT INTO historial_estado_recurso (
        id_recurso,
        id_estado_operativo_anterior,
        id_estado_operativo_nuevo,
        id_estado_fisico_anterior,
        id_estado_fisico_nuevo,
        motivo,
        id_custodio,
        fecha_cambio
    ) VALUES (
        NEW.id_recurso,
        NULL,
        NEW.id_estado_operativo,
        NULL,
        NEW.id_estado_fisico,
        'Registro inicial en inventario del laboratorio',
        NEW.id_custodio,
        NOW()
    );
END $$

DELIMITER ;


-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (Wire Core) - UNAH Choluteca
-- Archivo: 03_stored_procedures.sql
-- Toda la lógica de negocio encapsulada en 30 Procedimientos Almacenados
-- sobre el esquema normalizado de 25 tablas (3FN / BCNF).
-- ============================================================================

USE lab_unah_choluteca;

DELIMITER $$

-- ============================================================================
-- MÓDULO 0: AUTENTICACIÓN Y CUSTODIOS
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_auth_obtener_custodio $$
CREATE PROCEDURE sp_auth_obtener_custodio(
    IN p_usuario_login VARCHAR(120)
)
BEGIN
    SELECT
        c.id_custodio,
        c.codigo_empleado,
        c.nombre_completo,
        c.cargo,
        a.nombre_area AS area_asignada,
        c.correo,
        c.usuario_login,
        c.password_hash,
        c.password_salt,
        rs.codigo_rol AS rol,
        c.activo
    FROM custodios c
    INNER JOIN areas_laboratorio a ON a.id_area = c.id_area
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE LOWER(c.usuario_login) = LOWER(TRIM(p_usuario_login))
       OR LOWER(IFNULL(c.correo, '')) = LOWER(TRIM(p_usuario_login))
    LIMIT 1;
END $$

DROP PROCEDURE IF EXISTS sp_custodios_listar $$
CREATE PROCEDURE sp_custodios_listar()
BEGIN
    SELECT
        c.id_custodio,
        c.codigo_empleado,
        c.nombre_completo,
        c.cargo,
        a.nombre_area AS area_asignada,
        c.correo,
        c.usuario_login,
        rs.codigo_rol AS rol,
        c.activo
    FROM custodios c
    INNER JOIN areas_laboratorio a ON a.id_area = c.id_area
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    ORDER BY
        CASE rs.codigo_rol
            WHEN 'JEFE_LABORATORIO' THEN 1
            WHEN 'CUSTODIO' THEN 2
            ELSE 3
        END,
        c.nombre_completo ASC;
END $$

DROP PROCEDURE IF EXISTS sp_custodios_guardar $$
CREATE PROCEDURE sp_custodios_guardar(
    IN p_id_custodio INT,
    IN p_codigo_empleado VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_cargo VARCHAR(100),
    IN p_area_asignada VARCHAR(120),
    IN p_correo VARCHAR(120),
    IN p_usuario_login VARCHAR(60),
    IN p_password_hash CHAR(64),
    IN p_password_salt CHAR(32),
    IN p_rol VARCHAR(30),
    IN p_activo TINYINT,
    OUT p_id_resultado INT
)
BEGIN
    DECLARE v_id_rol INT;
    DECLARE v_id_area INT;
    DECLARE v_cust_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF IFNULL(TRIM(p_area_asignada), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El área asignada al custodio es obligatoria.';
    END IF;

    SELECT id_rol INTO v_id_rol
    FROM roles_sistema
    WHERE codigo_rol = TRIM(p_rol)
    LIMIT 1;

    IF v_id_rol IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El rol especificado no existe en el catálogo del sistema.';
    END IF;

    SELECT id_area INTO v_id_area
    FROM areas_laboratorio
    WHERE LOWER(nombre_area) = LOWER(TRIM(p_area_asignada))
    LIMIT 1;

    IF v_id_area IS NULL THEN
        INSERT INTO areas_laboratorio (codigo_area, nombre_area, edificio, descripcion, activo)
        VALUES (
            CONCAT('AR-', DATE_FORMAT(NOW(), '%H%i%s'), '-', LPAD(FLOOR(RAND() * 10000), 4, '0')),
            TRIM(p_area_asignada),
            'Campus UNAH Choluteca',
            'Área registrada automáticamente desde gestión de custodios',
            1
        );
        SET v_id_area = LAST_INSERT_ID();
    END IF;

    IF p_id_custodio IS NULL OR p_id_custodio <= 0 THEN
        IF p_password_hash IS NULL OR CHAR_LENGTH(TRIM(p_password_hash)) <> 64
           OR p_password_salt IS NULL OR CHAR_LENGTH(TRIM(p_password_salt)) = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe proporcionar una contraseña y salt válidos para el nuevo custodio.';
        END IF;

        INSERT INTO custodios (
            codigo_empleado, nombre_completo, cargo, id_area, id_rol, correo,
            usuario_login, password_hash, password_salt, activo
        ) VALUES (
            TRIM(p_codigo_empleado), TRIM(p_nombre_completo), TRIM(p_cargo), v_id_area, v_id_rol,
            NULLIF(TRIM(p_correo), ''), TRIM(p_usuario_login), p_password_hash, p_password_salt, IFNULL(p_activo, 1)
        );
        SET p_id_resultado = LAST_INSERT_ID();
    ELSE
        SELECT COUNT(*) INTO v_cust_existe FROM custodios WHERE id_custodio = p_id_custodio;
        IF v_cust_existe = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se encontró el custodio indicado para actualizar.';
        END IF;

        UPDATE custodios
        SET
            codigo_empleado = TRIM(p_codigo_empleado),
            nombre_completo = TRIM(p_nombre_completo),
            cargo = TRIM(p_cargo),
            id_area = v_id_area,
            id_rol = v_id_rol,
            correo = NULLIF(TRIM(p_correo), ''),
            usuario_login = TRIM(p_usuario_login),
            password_hash = IF(p_password_hash IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_hash)) = 64
                               AND p_password_salt IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_salt)) > 0,
                               p_password_hash, password_hash),
            password_salt = IF(p_password_hash IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_hash)) = 64
                               AND p_password_salt IS NOT NULL AND CHAR_LENGTH(TRIM(p_password_salt)) > 0,
                               p_password_salt, password_salt),
            activo = IFNULL(p_activo, 1)
        WHERE id_custodio = p_id_custodio;

        SET p_id_resultado = p_id_custodio;
    END IF;

    COMMIT;
END $$

-- ============================================================================
-- MÓDULO 1: CATÁLOGOS Y USUARIOS SOLICITANTES (ESTUDIANTES / DOCENTES)
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_carreras_listar $$
CREATE PROCEDURE sp_carreras_listar()
BEGIN
    SELECT id_carrera, codigo_carrera, nombre, es_carrera_sistemas, activo
    FROM carreras
    WHERE activo = 1
    ORDER BY es_carrera_sistemas DESC, nombre ASC;
END $$

DROP PROCEDURE IF EXISTS sp_categorias_listar $$
CREATE PROCEDURE sp_categorias_listar()
BEGIN
    SELECT id_categoria, nombre, descripcion, activo
    FROM categorias_recurso
    WHERE activo = 1
    ORDER BY nombre ASC;
END $$

DROP PROCEDURE IF EXISTS sp_usuarios_listar $$
CREATE PROCEDURE sp_usuarios_listar(
    IN p_filtro VARCHAR(120),
    IN p_tipo_usuario VARCHAR(20),
    IN p_solo_activos TINYINT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    SELECT
        u.id_usuario,
        u.tipo_usuario,
        u.identificador_institucional,
        u.nombre_completo,
        u.id_carrera,
        IFNULL(c.nombre, 'N/A (Docente)') AS carrera_nombre,
        IFNULL(c.es_carrera_sistemas, 0) AS es_carrera_sistemas,
        u.correo,
        u.telefono,
        u.activo,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'ACTIVO' AND p.fecha_hora_limite >= NOW()) AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND (p.estado_prestamo = 'VENCIDO' OR (p.estado_prestamo = 'ACTIVO' AND p.fecha_hora_limite < NOW()))) AS prestamos_vencidos,
        (
            SELECT COUNT(*)
            FROM incidencias i
            INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
            WHERE i.id_responsable_usuario = u.id_usuario
              AND i.estado_incidencia <> 'RESUELTA'
              AND ti.bloquea_prestamos = 1
        ) AS incidencias_pendientes
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE
        (p_solo_activos IS NULL OR p_solo_activos = 0 OR u.activo = 1)
        AND (p_tipo_usuario IS NULL OR TRIM(p_tipo_usuario) = '' OR p_tipo_usuario = 'TODOS' OR u.tipo_usuario = p_tipo_usuario)
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR u.identificador_institucional LIKE v_like
            OR u.nombre_completo LIKE v_like
            OR IFNULL(c.nombre, '') LIKE v_like
        )
    ORDER BY u.tipo_usuario ASC, u.nombre_completo ASC;
END $$

DROP PROCEDURE IF EXISTS sp_usuarios_crear $$
CREATE PROCEDURE sp_usuarios_crear(
    IN p_tipo_usuario VARCHAR(20),
    IN p_identificador VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_id_carrera INT,
    IN p_correo VARCHAR(120),
    IN p_telefono VARCHAR(30),
    OUT p_id_usuario INT
)
BEGIN
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_tipo_usuario IS NULL OR p_tipo_usuario <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se permiten estudiantes activos de la UNAH con Número de Cuenta.';
    END IF;

    IF p_identificador IS NULL OR TRIM(p_identificador) NOT REGEXP '^(19|20)[0-9]{9}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ej. 20232000145).';
    END IF;

    IF p_id_carrera IS NULL OR p_id_carrera <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Todo estudiante debe tener una carrera universitaria asignada.';
    END IF;

    IF NULLIF(TRIM(p_telefono), '') IS NOT NULL AND TRIM(p_telefono) NOT REGEXP '^[23789][0-9]{3}-?[0-9]{4}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El teléfono de Honduras debe tener 8 dígitos e iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL AND TRIM(p_correo) NOT REGEXP '^[^[:space:]@,;:]+@[^[:space:]@,;:]+\\.[^[:space:]@,;:]{2,}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingrese un correo electrónico institucional válido.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM usuarios_solicitantes
    WHERE identificador_institucional = TRIM(p_identificador);

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un estudiante registrado con ese Número de Cuenta UNAH.';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL THEN
        SELECT COUNT(*) INTO v_existe
        FROM usuarios_solicitantes
        WHERE LOWER(TRIM(correo)) = LOWER(TRIM(p_correo));

        IF v_existe > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ya existe un estudiante registrado con ese correo institucional.';
        END IF;
    END IF;

    INSERT INTO usuarios_solicitantes (
        tipo_usuario, identificador_institucional, nombre_completo, id_carrera, correo, telefono, activo
    ) VALUES (
        'ESTUDIANTE',
        TRIM(p_identificador),
        TRIM(p_nombre_completo),
        p_id_carrera,
        NULLIF(LOWER(TRIM(p_correo)), ''),
        NULLIF(TRIM(p_telefono), ''),
        1
    );

    SET p_id_usuario = LAST_INSERT_ID();
    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_usuarios_actualizar $$
CREATE PROCEDURE sp_usuarios_actualizar(
    IN p_id_usuario INT,
    IN p_tipo_usuario VARCHAR(20),
    IN p_identificador VARCHAR(30),
    IN p_nombre_completo VARCHAR(120),
    IN p_id_carrera INT,
    IN p_correo VARCHAR(120),
    IN p_telefono VARCHAR(30),
    IN p_activo TINYINT
)
BEGIN
    DECLARE v_existe INT DEFAULT 0;
    DECLARE v_usuario_existe INT DEFAULT 0;
    DECLARE v_prestamos_pend INT DEFAULT 0;
    DECLARE v_incidencias_pend INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF p_tipo_usuario IS NULL OR p_tipo_usuario <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se permiten estudiantes activos de la UNAH.';
    END IF;

    SELECT COUNT(*) INTO v_usuario_existe
    FROM usuarios_solicitantes
    WHERE id_usuario = p_id_usuario;

    IF v_usuario_existe = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Usuario solicitante no encontrado.';
    END IF;

    IF IFNULL(p_activo, 1) = 0 THEN
        SELECT COUNT(*) INTO v_prestamos_pend
        FROM prestamos
        WHERE id_solicitante = p_id_usuario
          AND estado_prestamo IN ('ACTIVO', 'VENCIDO');

        IF v_prestamos_pend > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede desactivar al estudiante mientras tenga préstamos activos o vencidos.';
        END IF;

        SELECT COUNT(*) INTO v_incidencias_pend
        FROM incidencias i
        INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
        WHERE i.id_responsable_usuario = p_id_usuario
          AND i.estado_incidencia <> 'RESUELTA'
          AND ti.bloquea_prestamos = 1;

        IF v_incidencias_pend > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede desactivar al estudiante mientras tenga incidencias bloqueantes abiertas.';
        END IF;
    END IF;

    IF p_identificador IS NULL OR TRIM(p_identificador) NOT REGEXP '^(19|20)[0-9]{9}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El Número de Cuenta UNAH debe tener exactamente 11 dígitos (ej. 20232000145).';
    END IF;

    IF p_id_carrera IS NULL OR p_id_carrera <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Todo estudiante debe tener una carrera asignada.';
    END IF;

    IF NULLIF(TRIM(p_telefono), '') IS NOT NULL AND TRIM(p_telefono) NOT REGEXP '^[23789][0-9]{3}-?[0-9]{4}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El teléfono de Honduras debe tener 8 dígitos e iniciar con 2, 3, 7, 8 o 9 (ej. 9845-1122).';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL AND TRIM(p_correo) NOT REGEXP '^[^[:space:]@,;:]+@[^[:space:]@,;:]+\\.[^[:space:]@,;:]{2,}$' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Ingrese un correo electrónico institucional válido.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM usuarios_solicitantes
    WHERE identificador_institucional = TRIM(p_identificador)
      AND id_usuario <> p_id_usuario;

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Otro estudiante ya utiliza ese Número de Cuenta UNAH.';
    END IF;

    IF NULLIF(TRIM(p_correo), '') IS NOT NULL THEN
        SELECT COUNT(*) INTO v_existe
        FROM usuarios_solicitantes
        WHERE LOWER(TRIM(correo)) = LOWER(TRIM(p_correo))
          AND id_usuario <> p_id_usuario;

        IF v_existe > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Otro estudiante ya utiliza ese correo institucional.';
        END IF;
    END IF;

    UPDATE usuarios_solicitantes
    SET
        tipo_usuario = 'ESTUDIANTE',
        identificador_institucional = TRIM(p_identificador),
        nombre_completo = TRIM(p_nombre_completo),
        id_carrera = p_id_carrera,
        correo = NULLIF(LOWER(TRIM(p_correo)), ''),
        telefono = NULLIF(TRIM(p_telefono), ''),
        activo = IFNULL(p_activo, 1)
    WHERE id_usuario = p_id_usuario;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_usuarios_verificar_elegibilidad $$
CREATE PROCEDURE sp_usuarios_verificar_elegibilidad(
    IN p_id_usuario INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        u.id_usuario,
        u.tipo_usuario,
        u.identificador_institucional,
        u.nombre_completo,
        u.activo,
        IFNULL(c.nombre, 'Sin carrera asignada') AS carrera_nombre,
        IFNULL(c.es_carrera_sistemas, 0) AS es_carrera_sistemas,
        0 AS requiere_docente_responsable,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'ACTIVO') AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.id_solicitante = u.id_usuario AND p.estado_prestamo = 'VENCIDO') AS prestamos_vencidos,
        (
            SELECT COUNT(*)
            FROM incidencias i
            INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
            WHERE i.id_responsable_usuario = u.id_usuario
              AND i.estado_incidencia <> 'RESUELTA'
              AND ti.bloquea_prestamos = 1
        ) AS incidencias_abiertas
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE u.id_usuario = p_id_usuario;
END $$

-- ============================================================================
-- MÓDULO 2: INVENTARIO, IMÁGENES, KITS Y VIDA ÚTIL DE RECURSOS
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_recursos_listar $$
CREATE PROCEDURE sp_recursos_listar(
    IN p_filtro VARCHAR(120),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_estado_operativo VARCHAR(30),
    IN p_solo_activos TINYINT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    SELECT
        v.id_recurso,
        v.numero_inventario,
        v.nombre,
        v.descripcion,
        v.id_categoria,
        v.categoria_nombre,
        v.id_custodio,
        v.custodio_nombre,
        v.custodio_area,
        v.es_kit,
        v.cantidad_total,
        v.cantidad_disponible,
        v.estado_fisico,
        v.estado_operativo,
        v.ubicacion,
        v.fecha_adquisicion,
        v.vida_util_meses,
        v.meses_uso_actual,
        v.observaciones_fisicas,
        v.imagen_ruta,
        v.activo,
        v.cantidad_componentes_kit
    FROM vw_inventario_completo v
    WHERE
        (p_solo_activos IS NULL OR p_solo_activos = 0 OR v.activo = 1)
        AND (p_id_categoria IS NULL OR p_id_categoria <= 0 OR v.id_categoria = p_id_categoria)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR v.id_custodio = p_id_custodio)
        AND (p_estado_operativo IS NULL OR TRIM(p_estado_operativo) = '' OR p_estado_operativo = 'TODOS' OR v.estado_operativo = p_estado_operativo)
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR v.numero_inventario LIKE v_like
            OR v.nombre LIKE v_like
            OR IFNULL(v.descripcion, '') LIKE v_like
            OR IFNULL(v.ubicacion, '') LIKE v_like
            OR v.custodio_nombre LIKE v_like
        )
    ORDER BY v.categoria_nombre ASC, v.nombre ASC;
END $$

DROP PROCEDURE IF EXISTS sp_recursos_crear $$
CREATE PROCEDURE sp_recursos_crear(
    IN p_numero_inventario VARCHAR(50),
    IN p_nombre VARCHAR(120),
    IN p_descripcion VARCHAR(500),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_es_kit TINYINT,
    IN p_cantidad_total INT,
    IN p_estado_fisico VARCHAR(20),
    IN p_ubicacion VARCHAR(120),
    IN p_fecha_adquisicion DATE,
    IN p_vida_util_meses INT,
    IN p_observaciones_fisicas VARCHAR(500),
    IN p_imagen_ruta VARCHAR(260),
    IN p_id_custodio_ejecuta INT,
    OUT p_id_recurso INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_id_area_custodio INT;
    DECLARE v_id_estado_fisico INT;
    DECLARE v_id_estado_op INT;
    DECLARE v_id_ubicacion INT DEFAULT NULL;
    DECLARE v_existe INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para registrar recursos en inventario.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND p_id_custodio <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un custodio solo puede registrar recursos asignados a su propia custodia.';
    END IF;

    IF IFNULL(TRIM(p_numero_inventario), '') = '' OR IFNULL(TRIM(p_nombre), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El número de inventario y nombre del recurso son obligatorios.';
    END IF;

    SELECT COUNT(*) INTO v_existe FROM recursos WHERE numero_inventario = TRIM(p_numero_inventario);
    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El número de inventario institucional ya está asignado a otro bien.';
    END IF;

    IF p_cantidad_total IS NULL OR p_cantidad_total < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total debe ser mayor o igual a 1.';
    END IF;

    SELECT id_estado_fisico INTO v_id_estado_fisico
    FROM estados_fisicos
    WHERE codigo = IFNULL(NULLIF(TRIM(p_estado_fisico), ''), 'OPTIMO')
    LIMIT 1;

    IF v_id_estado_fisico IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado físico no válido en catálogo.';
    END IF;

    SELECT id_estado_operativo INTO v_id_estado_op
    FROM estados_operativos
    WHERE codigo = 'DISPONIBLE'
    LIMIT 1;

    SELECT id_area INTO v_id_area_custodio
    FROM custodios
    WHERE id_custodio = p_id_custodio AND activo = 1;

    IF v_id_area_custodio IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El custodio asignado no existe o está inactivo.';
    END IF;

    IF NULLIF(TRIM(p_ubicacion), '') IS NOT NULL THEN
        SELECT id_ubicacion INTO v_id_ubicacion
        FROM ubicaciones_fisicas
        WHERE LOWER(nombre_ubicacion) = LOWER(TRIM(p_ubicacion))
        LIMIT 1;

        IF v_id_ubicacion IS NULL THEN
            INSERT INTO ubicaciones_fisicas (id_area, codigo_ubicacion, nombre_ubicacion, tipo_espacio, activo)
            VALUES (
                v_id_area_custodio,
                CONCAT('UB-', DATE_FORMAT(NOW(), '%H%i%s'), '-', FLOOR(100 + RAND() * 899)),
                TRIM(p_ubicacion),
                'Ubicación registrada en inventario',
                1
            );
            SET v_id_ubicacion = LAST_INSERT_ID();
        END IF;
    END IF;

    INSERT INTO recursos (
        numero_inventario, nombre, descripcion, id_categoria, id_custodio, id_ubicacion,
        es_kit, cantidad_total, cantidad_disponible, id_estado_fisico, id_estado_operativo,
        fecha_adquisicion, vida_util_meses, observaciones_fisicas, activo
    ) VALUES (
        TRIM(p_numero_inventario),
        TRIM(p_nombre),
        NULLIF(TRIM(p_descripcion), ''),
        p_id_categoria,
        p_id_custodio,
        v_id_ubicacion,
        IFNULL(p_es_kit, 0),
        p_cantidad_total,
        p_cantidad_total,
        v_id_estado_fisico,
        v_id_estado_op,
        p_fecha_adquisicion,
        p_vida_util_meses,
        NULLIF(TRIM(p_observaciones_fisicas), ''),
        1
    );

    SET p_id_recurso = LAST_INSERT_ID();

    IF NULLIF(TRIM(p_imagen_ruta), '') IS NOT NULL THEN
        INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio)
        VALUES (p_id_recurso, TRIM(p_imagen_ruta), TRIM(p_nombre), 1, 1, p_id_custodio_ejecuta);
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_recursos_actualizar $$
CREATE PROCEDURE sp_recursos_actualizar(
    IN p_id_recurso INT,
    IN p_numero_inventario VARCHAR(50),
    IN p_nombre VARCHAR(120),
    IN p_descripcion VARCHAR(500),
    IN p_id_categoria INT,
    IN p_id_custodio INT,
    IN p_es_kit TINYINT,
    IN p_cantidad_total INT,
    IN p_estado_fisico VARCHAR(20),
    IN p_ubicacion VARCHAR(120),
    IN p_fecha_adquisicion DATE,
    IN p_vida_util_meses INT,
    IN p_observaciones_fisicas VARCHAR(500),
    IN p_imagen_ruta VARCHAR(260),
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_actual INT;
    DECLARE v_id_area_custodio INT;
    DECLARE v_cant_total_actual INT;
    DECLARE v_cant_disp_actual INT;
    DECLARE v_prestados INT DEFAULT 0;
    DECLARE v_nueva_disp INT;
    DECLARE v_id_op_actual INT;
    DECLARE v_id_op_nuevo INT;
    DECLARE v_id_fis_actual INT;
    DECLARE v_op_codigo VARCHAR(30);
    DECLARE v_id_fis_nuevo INT;
    DECLARE v_id_ubicacion INT DEFAULT NULL;
    DECLARE v_existe INT DEFAULT 0;
    DECLARE v_id_img_existente INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para modificar recursos del inventario.';
    END IF;

    SELECT r.id_custodio, r.cantidad_total, r.cantidad_disponible, r.id_estado_operativo, r.id_estado_fisico, eo.codigo
    INTO v_custodio_actual, v_cant_total_actual, v_cant_disp_actual, v_id_op_actual, v_id_fis_actual, v_op_codigo
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    WHERE r.id_recurso = p_id_recurso
    FOR UPDATE;

    IF v_custodio_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND v_custodio_actual <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acceso denegado: este recurso pertenece a otro custodio autorizado.';
    END IF;

    SELECT COUNT(*) INTO v_existe
    FROM recursos
    WHERE numero_inventario = TRIM(p_numero_inventario)
      AND id_recurso <> p_id_recurso;

    IF v_existe > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Otro recurso ya posee ese número de inventario.';
    END IF;

    IF p_cantidad_total IS NULL OR p_cantidad_total < 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total debe ser mayor o igual a 1.';
    END IF;

    SELECT IFNULL(SUM(dp.cantidad_prestada - dp.cantidad_devuelta), 0)
    INTO v_prestados
    FROM detalle_prestamo dp
    INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
    WHERE dp.id_recurso = p_id_recurso
      AND dp.devuelto = 0
      AND p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

    IF p_cantidad_total < v_prestados THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad total no puede ser menor a las unidades actualmente en préstamo activo.';
    END IF;

    IF v_op_codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') THEN
        SET v_nueva_disp = 0;
        SET v_id_op_nuevo = v_id_op_actual;
    ELSE
        SET v_nueva_disp = p_cantidad_total - v_prestados;
        SELECT id_estado_operativo INTO v_id_op_nuevo
        FROM estados_operativos
        WHERE codigo = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO')
        LIMIT 1;
    END IF;

    SELECT id_estado_fisico INTO v_id_fis_nuevo
    FROM estados_fisicos
    WHERE codigo = TRIM(p_estado_fisico)
    LIMIT 1;

    IF v_id_fis_nuevo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado físico no válido en catálogo.';
    END IF;

    SELECT id_area INTO v_id_area_custodio
    FROM custodios
    WHERE id_custodio = IF(v_rol_ejecuta = 'JEFE_LABORATORIO', p_id_custodio, v_custodio_actual);

    IF NULLIF(TRIM(p_ubicacion), '') IS NOT NULL THEN
        SELECT id_ubicacion INTO v_id_ubicacion
        FROM ubicaciones_fisicas
        WHERE LOWER(nombre_ubicacion) = LOWER(TRIM(p_ubicacion))
        LIMIT 1;

        IF v_id_ubicacion IS NULL THEN
            INSERT INTO ubicaciones_fisicas (id_area, codigo_ubicacion, nombre_ubicacion, tipo_espacio, activo)
            VALUES (
                v_id_area_custodio,
                CONCAT('UB-', DATE_FORMAT(NOW(), '%H%i%s'), '-', FLOOR(100 + RAND() * 899)),
                TRIM(p_ubicacion),
                'Ubicación registrada en inventario',
                1
            );
            SET v_id_ubicacion = LAST_INSERT_ID();
        END IF;
    END IF;

    UPDATE recursos
    SET
        numero_inventario = TRIM(p_numero_inventario),
        nombre = TRIM(p_nombre),
        descripcion = NULLIF(TRIM(p_descripcion), ''),
        id_categoria = p_id_categoria,
        id_custodio = IF(v_rol_ejecuta = 'JEFE_LABORATORIO', p_id_custodio, v_custodio_actual),
        id_ubicacion = v_id_ubicacion,
        es_kit = IFNULL(p_es_kit, 0),
        cantidad_total = p_cantidad_total,
        cantidad_disponible = v_nueva_disp,
        id_estado_operativo = IFNULL(v_id_op_nuevo, v_id_op_actual),
        id_estado_fisico = v_id_fis_nuevo,
        fecha_adquisicion = p_fecha_adquisicion,
        vida_util_meses = p_vida_util_meses,
        observaciones_fisicas = NULLIF(TRIM(p_observaciones_fisicas), '')
    WHERE id_recurso = p_id_recurso;

    IF IFNULL(p_es_kit, 0) = 0 THEN
        UPDATE kit_componentes
        SET activo = 0
        WHERE id_recurso = p_id_recurso
          AND activo = 1;
    END IF;

    UPDATE recurso_imagenes
    SET es_principal = 0
    WHERE id_recurso = p_id_recurso;

    IF NULLIF(TRIM(p_imagen_ruta), '') IS NOT NULL THEN
        SELECT id_imagen INTO v_id_img_existente
        FROM recurso_imagenes
        WHERE id_recurso = p_id_recurso
          AND ruta_archivo = TRIM(p_imagen_ruta)
        ORDER BY id_imagen ASC
        LIMIT 1;

        IF v_id_img_existente IS NOT NULL THEN
            UPDATE recurso_imagenes SET es_principal = 1 WHERE id_imagen = v_id_img_existente;
        ELSE
            INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio)
            VALUES (p_id_recurso, TRIM(p_imagen_ruta), TRIM(p_nombre), 1, 1, p_id_custodio_ejecuta);
        END IF;
    END IF;

    IF v_id_fis_actual <> v_id_fis_nuevo OR IFNULL(v_id_op_nuevo, v_id_op_actual) <> v_id_op_actual THEN
        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            p_id_recurso, v_id_op_actual, IFNULL(v_id_op_nuevo, v_id_op_actual),
            v_id_fis_actual, v_id_fis_nuevo,
            'Actualización de ficha técnica / inventario del recurso',
            p_id_custodio_ejecuta, NOW()
        );
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_recursos_cambiar_estado $$
CREATE PROCEDURE sp_recursos_cambiar_estado(
    IN p_id_recurso INT,
    IN p_nuevo_estado_operativo VARCHAR(30),
    IN p_nuevo_estado_fisico VARCHAR(20),
    IN p_motivo VARCHAR(300),
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_actual INT;
    DECLARE v_id_op_anterior INT;
    DECLARE v_op_ant_cod VARCHAR(30);
    DECLARE v_id_fis_anterior INT;
    DECLARE v_id_op_nuevo INT;
    DECLARE v_id_fis_nuevo INT;
    DECLARE v_total INT;
    DECLARE v_en_prestamo_activo INT DEFAULT 0;
    DECLARE v_nueva_disp INT;
    DECLARE v_op_norm VARCHAR(30);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SET v_op_norm = UPPER(TRIM(IFNULL(p_nuevo_estado_operativo, '')));

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para cambiar el estado de recursos.';
    END IF;

    SELECT r.id_custodio, r.id_estado_operativo, eo.codigo, r.id_estado_fisico, r.cantidad_total
    INTO v_custodio_actual, v_id_op_anterior, v_op_ant_cod, v_id_fis_anterior, v_total
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    WHERE r.id_recurso = p_id_recurso
    FOR UPDATE;

    IF v_custodio_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado.';
    END IF;

    IF v_rol_ejecuta = 'CUSTODIO' AND v_custodio_actual <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el custodio responsable o Jefatura pueden cambiar el estado de este recurso.';
    END IF;

    SELECT id_estado_operativo INTO v_id_op_nuevo
    FROM estados_operativos
    WHERE codigo = v_op_norm
    LIMIT 1;

    IF v_id_op_nuevo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Estado operativo no válido.';
    END IF;

    IF NULLIF(TRIM(p_nuevo_estado_fisico), '') IS NOT NULL THEN
        SELECT id_estado_fisico INTO v_id_fis_nuevo
        FROM estados_fisicos
        WHERE codigo = TRIM(p_nuevo_estado_fisico)
        LIMIT 1;
    ELSE
        SET v_id_fis_nuevo = v_id_fis_anterior;
    END IF;

    SELECT IFNULL(SUM(dp.cantidad_prestada - dp.cantidad_devuelta), 0)
    INTO v_en_prestamo_activo
    FROM detalle_prestamo dp
    INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
    WHERE dp.id_recurso = p_id_recurso
      AND dp.devuelto = 0
      AND p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

    IF v_en_prestamo_activo > 0 AND v_op_norm IN ('EN_REPARACION', 'DADO_DE_BAJA') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El recurso tiene unidades actualmente en préstamo activo. Registre primero su devolución.';
    END IF;

    IF v_op_norm = 'DISPONIBLE' AND (v_total - v_en_prestamo_activo) <= 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Todas las unidades están en préstamo activo; no hay stock disponible.';
    END IF;

    SET v_nueva_disp = CASE
        WHEN v_op_norm = 'DISPONIBLE' THEN GREATEST(0, v_total - v_en_prestamo_activo)
        ELSE 0
    END;

    UPDATE recursos
    SET
        id_estado_operativo = v_id_op_nuevo,
        id_estado_fisico = IFNULL(v_id_fis_nuevo, v_id_fis_anterior),
        cantidad_disponible = v_nueva_disp,
        activo = IF(v_op_norm = 'DADO_DE_BAJA', 0, 1)
    WHERE id_recurso = p_id_recurso;

    INSERT INTO historial_estado_recurso (
        id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
        id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
    ) VALUES (
        p_id_recurso,
        v_id_op_anterior,
        v_id_op_nuevo,
        v_id_fis_anterior,
        IFNULL(v_id_fis_nuevo, v_id_fis_anterior),
        IFNULL(NULLIF(TRIM(p_motivo), ''), 'Cambio de estado operativo'),
        p_id_custodio_ejecuta,
        NOW()
    );

    IF v_op_norm IN ('DISPONIBLE', 'DADO_DE_BAJA') THEN
        UPDATE mantenimientos_recurso
        SET
            estado_mantenimiento = 'COMPLETADO',
            fecha_egreso = NOW(),
            trabajo_realizado = IFNULL(NULLIF(TRIM(p_motivo), ''), 'Cerrado desde cambio de estado de inventario')
        WHERE id_recurso = p_id_recurso
          AND estado_mantenimiento = 'EN_PROCESO';
    ELSEIF v_op_norm = 'EN_REPARACION' AND v_op_ant_cod <> 'EN_REPARACION' THEN
        INSERT INTO mantenimientos_recurso (
            id_recurso, id_incidencia, id_custodio_responsable,
            tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico
        ) VALUES (
            p_id_recurso, NULL, p_id_custodio_ejecuta,
            'CORRECTIVO', 'EN_PROCESO', NOW(),
            IFNULL(NULLIF(TRIM(p_motivo), ''), 'Enviado a mantenimiento desde gestión de inventario')
        );
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_kit_componentes_listar $$
CREATE PROCEDURE sp_kit_componentes_listar(
    IN p_id_recurso INT
)
BEGIN
    SELECT
        kc.id_componente,
        kc.id_recurso,
        ca.nombre AS nombre_componente,
        kc.cantidad_incluida,
        kc.observaciones
    FROM kit_componentes kc
    INNER JOIN catalogo_accesorios ca ON ca.id_accesorio = kc.id_accesorio
    WHERE kc.id_recurso = p_id_recurso
      AND kc.activo = 1
    ORDER BY ca.nombre ASC;
END $$

DROP PROCEDURE IF EXISTS sp_kit_componentes_agregar $$
CREATE PROCEDURE sp_kit_componentes_agregar(
    IN p_id_recurso INT,
    IN p_nombre_componente VARCHAR(120),
    IN p_cantidad_incluida INT,
    IN p_observaciones VARCHAR(255),
    IN p_id_custodio_ejecuta INT,
    OUT p_id_componente INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_recurso INT;
    DECLARE v_rec_activo TINYINT DEFAULT 0;
    DECLARE v_id_accesorio INT DEFAULT NULL;
    DECLARE v_comp_existente INT DEFAULT NULL;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF IFNULL(TRIM(p_nombre_componente), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del componente del kit es obligatorio.';
    END IF;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    SELECT id_custodio, activo INTO v_custodio_recurso, v_rec_activo FROM recursos WHERE id_recurso = p_id_recurso;

    IF v_custodio_recurso IS NULL OR v_rec_activo = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso/Kit no encontrado o dado de baja.';
    END IF;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' OR (v_rol_ejecuta = 'CUSTODIO' AND v_custodio_recurso <> p_id_custodio_ejecuta) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para editar componentes de este recurso.';
    END IF;

    UPDATE recursos SET es_kit = 1 WHERE id_recurso = p_id_recurso AND es_kit = 0;

    SELECT id_accesorio INTO v_id_accesorio
    FROM catalogo_accesorios
    WHERE LOWER(nombre) = LOWER(TRIM(p_nombre_componente))
    LIMIT 1;

    IF v_id_accesorio IS NULL THEN
        INSERT INTO catalogo_accesorios (nombre, tipo_accesorio, es_consumible, activo)
        VALUES (TRIM(p_nombre_componente), 'Herramienta / Accesorio de Kit', 0, 1);
        SET v_id_accesorio = LAST_INSERT_ID();
    ELSE
        UPDATE catalogo_accesorios SET activo = 1 WHERE id_accesorio = v_id_accesorio AND activo = 0;
    END IF;

    SELECT id_componente INTO v_comp_existente
    FROM kit_componentes
    WHERE id_recurso = p_id_recurso AND id_accesorio = v_id_accesorio
    LIMIT 1;

    IF v_comp_existente IS NOT NULL THEN
        UPDATE kit_componentes
        SET
            observaciones = IF(activo = 0, NULLIF(TRIM(p_observaciones), ''), IFNULL(NULLIF(TRIM(p_observaciones), ''), observaciones)),
            cantidad_incluida = IF(activo = 0, GREATEST(1, IFNULL(p_cantidad_incluida, 1)), cantidad_incluida + GREATEST(1, IFNULL(p_cantidad_incluida, 1))),
            activo = 1
        WHERE id_componente = v_comp_existente;
        SET p_id_componente = v_comp_existente;
    ELSE
        INSERT INTO kit_componentes (id_recurso, id_accesorio, cantidad_incluida, observaciones, activo)
        VALUES (p_id_recurso, v_id_accesorio, GREATEST(1, IFNULL(p_cantidad_incluida, 1)), NULLIF(TRIM(p_observaciones), ''), 1);
        SET p_id_componente = LAST_INSERT_ID();
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_kit_componentes_eliminar $$
CREATE PROCEDURE sp_kit_componentes_eliminar(
    IN p_id_componente INT,
    IN p_id_custodio_ejecuta INT
)
BEGIN
    DECLARE v_rol_ejecuta VARCHAR(30);
    DECLARE v_custodio_recurso INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_ejecuta
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    SELECT r.id_custodio INTO v_custodio_recurso
    FROM kit_componentes kc
    INNER JOIN recursos r ON r.id_recurso = kc.id_recurso
    WHERE kc.id_componente = p_id_componente AND kc.activo = 1;

    IF v_custodio_recurso IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Componente de kit no encontrado.';
    END IF;

    IF v_rol_ejecuta IS NULL OR v_rol_ejecuta = 'AUDITOR' OR (v_rol_ejecuta = 'CUSTODIO' AND v_custodio_recurso <> p_id_custodio_ejecuta) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para desactivar componentes de este kit.';
    END IF;

    UPDATE kit_componentes SET activo = 0 WHERE id_componente = p_id_componente;
    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_recurso_historial_listar $$
CREATE PROCEDURE sp_recurso_historial_listar(
    IN p_id_recurso INT
)
BEGIN
    SELECT
        h.id_historial,
        h.id_recurso,
        eo_ant.codigo AS estado_operativo_anterior,
        eo_nvo.codigo AS estado_operativo_nuevo,
        ef_ant.codigo AS estado_fisico_anterior,
        ef_nvo.codigo AS estado_fisico_nuevo,
        h.motivo,
        h.id_custodio,
        IFNULL(c.nombre_completo, 'Sistema') AS custodio_nombre,
        h.fecha_cambio
    FROM historial_estado_recurso h
    INNER JOIN estados_operativos eo_nvo ON eo_nvo.id_estado_operativo = h.id_estado_operativo_nuevo
    INNER JOIN estados_fisicos ef_nvo ON ef_nvo.id_estado_fisico = h.id_estado_fisico_nuevo
    LEFT JOIN estados_operativos eo_ant ON eo_ant.id_estado_operativo = h.id_estado_operativo_anterior
    LEFT JOIN estados_fisicos ef_ant ON ef_ant.id_estado_fisico = h.id_estado_fisico_anterior
    LEFT JOIN custodios c ON c.id_custodio = h.id_custodio
    WHERE h.id_recurso = p_id_recurso
    ORDER BY h.fecha_cambio DESC, h.id_historial DESC;
END $$

-- ============================================================================
-- MÓDULO 3: PRÉSTAMOS MULTI-ÍTEM Y DEVOLUCIONES CON VERIFICACIÓN FÍSICA
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_prestamo_registrar_completo $$
CREATE PROCEDURE sp_prestamo_registrar_completo(
    IN p_id_solicitante INT,
    IN p_id_docente_responsable INT,
    IN p_id_custodio_autoriza INT,
    IN p_fecha_hora_salida DATETIME,
    IN p_fecha_hora_limite DATETIME,
    IN p_es_excepcion_multidia TINYINT,
    IN p_justificacion_excepcion VARCHAR(300),
    IN p_proposito VARCHAR(255),
    IN p_observaciones VARCHAR(500),
    IN p_permitir_override_bloqueo TINYINT,
    IN p_items_json JSON,
    OUT p_id_prestamo INT,
    OUT p_codigo_prestamo VARCHAR(30)
)
BEGIN
    DECLARE v_rol_custodio VARCHAR(30);
    DECLARE v_puede_operar TINYINT DEFAULT 0;
    DECLARE v_puede_override TINYINT DEFAULT 0;
    DECLARE v_sol_tipo VARCHAR(20);
    DECLARE v_sol_activo TINYINT;
    DECLARE v_es_sistemas TINYINT DEFAULT 0;
    DECLARE v_doc_tipo VARCHAR(20);
    DECLARE v_doc_activo TINYINT;
    DECLARE v_vencidos INT DEFAULT 0;
    DECLARE v_incidencias_abiertas INT DEFAULT 0;
    DECLARE v_horas_duracion INT DEFAULT 0;

    DECLARE v_total_items INT DEFAULT 0;
    DECLARE v_idx INT DEFAULT 0;
    DECLARE v_id_recurso INT;
    DECLARE v_cantidad INT;
    DECLARE v_estado_fis_entrega VARCHAR(20);
    DECLARE v_id_estado_fis_entrega INT;
    DECLARE v_acc_verificados TINYINT;
    DECLARE v_obs_entrega VARCHAR(500);

    DECLARE v_rec_custodio INT;
    DECLARE v_rec_disp INT;
    DECLARE v_rec_op VARCHAR(30);
    DECLARE v_rec_permite TINYINT DEFAULT 0;
    DECLARE v_rec_activo TINYINT;
    DECLARE v_rec_nombre VARCHAR(120);
    DECLARE v_nueva_disp INT;
    DECLARE v_id_op_disponible INT;
    DECLARE v_id_op_prestado INT;
    DECLARE v_msg VARCHAR(300);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    START TRANSACTION;

    -- 1. Validar custodio autorizador desde roles_sistema
    SELECT rs.codigo_rol, rs.puede_operar, rs.puede_override_bloqueo
    INTO v_rol_custodio, v_puede_operar, v_puede_override
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_autoriza AND c.activo = 1;

    IF v_rol_custodio IS NULL OR v_puede_operar = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El usuario actual no está autorizado para aprobar entregas de préstamos.';
    END IF;

    -- 2. Validar solicitante (solo estudiantes UNAH activos)
    SELECT u.tipo_usuario, u.activo, IFNULL(c.es_carrera_sistemas, 0)
    INTO v_sol_tipo, v_sol_activo, v_es_sistemas
    FROM usuarios_solicitantes u
    LEFT JOIN carreras c ON c.id_carrera = u.id_carrera
    WHERE u.id_usuario = p_id_solicitante;

    IF v_sol_tipo IS NULL OR v_sol_activo = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El estudiante solicitante no existe o se encuentra inactivo.';
    END IF;

    IF v_sol_tipo <> 'ESTUDIANTE' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Los préstamos están habilitados únicamente para estudiantes registrados de la UNAH.';
    END IF;

    -- 3. Validar vencidos e incidencias abiertas bloqueantes
    SELECT COUNT(*) INTO v_vencidos
    FROM prestamos
    WHERE id_solicitante = p_id_solicitante
      AND estado_prestamo = 'VENCIDO';

    SELECT COUNT(*) INTO v_incidencias_abiertas
    FROM incidencias i
    INNER JOIN tipos_incidencia ti ON ti.id_tipo_incidencia = i.id_tipo_incidencia
    WHERE i.id_responsable_usuario = p_id_solicitante
      AND i.estado_incidencia <> 'RESUELTA'
      AND ti.bloquea_prestamos = 1;

    IF (v_vencidos > 0 OR v_incidencias_abiertas > 0) THEN
        IF IFNULL(p_permitir_override_bloqueo, 0) = 0 OR v_puede_override = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Préstamo bloqueado: solicitante con vencidos o incidencias pendientes (solo Jefatura autoriza excepción).';
        END IF;
    END IF;

    -- 4. Validar fechas y excepción multi-día
    IF p_fecha_hora_salida IS NULL OR p_fecha_hora_limite IS NULL OR p_fecha_hora_limite <= p_fecha_hora_salida THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha y hora límite de devolución debe ser posterior a la salida.';
    END IF;

    IF DATE(p_fecha_hora_salida) < CURDATE() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha de salida del préstamo no puede ser anterior a la fecha actual.';
    END IF;

    IF p_fecha_hora_limite <= NOW() THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La fecha y hora límite de devolución debe ser posterior al momento actual.';
    END IF;

    SET v_horas_duracion = TIMESTAMPDIFF(HOUR, p_fecha_hora_salida, p_fecha_hora_limite);
    IF (v_horas_duracion > 24 OR DATE(p_fecha_hora_limite) > DATE(p_fecha_hora_salida)) AND IFNULL(p_es_excepcion_multidia, 0) = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Un préstamo que supera la jornada diaria debe marcarse como excepción multi-día con justificación.';
    END IF;

    IF IFNULL(p_es_excepcion_multidia, 0) = 1 AND IFNULL(TRIM(p_justificacion_excepcion), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe indicar la justificación para la excepción de préstamo de varios días.';
    END IF;

    IF IFNULL(TRIM(p_proposito), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe especificar el propósito o práctica académica del préstamo.';
    END IF;

    -- 5. Validar JSON de ítems
    IF p_items_json IS NULL OR NOT JSON_VALID(p_items_json) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La lista de recursos del préstamo no tiene un formato válido.';
    END IF;

    SET v_total_items = JSON_LENGTH(p_items_json);
    IF v_total_items IS NULL OR v_total_items = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Debe agregar al menos un recurso al préstamo.';
    END IF;

    SELECT id_estado_operativo INTO v_id_op_disponible FROM estados_operativos WHERE codigo = 'DISPONIBLE' LIMIT 1;
    SELECT id_estado_operativo INTO v_id_op_prestado FROM estados_operativos WHERE codigo = 'PRESTADO' LIMIT 1;

    -- 6. Insertar encabezado de préstamo
    SET p_codigo_prestamo = CONCAT('PR-', DATE_FORMAT(NOW(), '%Y%m%d-%H%i%s'), '-', LPAD(FLOOR(RAND() * 1000), 3, '0'));

    INSERT INTO prestamos (
        codigo_prestamo, id_solicitante, id_docente_responsable, id_custodio_autoriza,
        fecha_hora_salida, fecha_hora_limite, es_excepcion_multidia, justificacion_excepcion,
        proposito, estado_prestamo, observaciones_generales
    ) VALUES (
        p_codigo_prestamo,
        p_id_solicitante,
        NULL,
        p_id_custodio_autoriza,
        p_fecha_hora_salida,
        p_fecha_hora_limite,
        IFNULL(p_es_excepcion_multidia, 0),
        NULLIF(TRIM(p_justificacion_excepcion), ''),
        TRIM(p_proposito),
        'ACTIVO',
        NULLIF(TRIM(p_observaciones), '')
    );

    SET p_id_prestamo = LAST_INSERT_ID();
    SET p_codigo_prestamo = CONCAT('PR-', DATE_FORMAT(NOW(), '%Y%m%d'), '-', LPAD(p_id_prestamo, 4, '0'));
    UPDATE prestamos SET codigo_prestamo = p_codigo_prestamo WHERE id_prestamo = p_id_prestamo;

    -- 7. Procesar cada ítem con bloqueo de fila FOR UPDATE
    SET v_idx = 0;
    WHILE v_idx < v_total_items DO
        SET v_id_recurso = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].idRecurso'))) AS SIGNED);
        SET v_cantidad = CAST(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].cantidad'))) AS SIGNED);
        SET v_estado_fis_entrega = JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].estadoFisicoEntrega')));
        SET v_acc_verificados = CASE
            WHEN LOWER(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].accesoriosVerificados')))) IN ('true', '1') THEN 1
            ELSE 0
        END;
        SET v_obs_entrega = CASE
            WHEN JSON_TYPE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].observacionesEntrega'))) = 'NULL' THEN NULL
            ELSE NULLIF(TRIM(JSON_UNQUOTE(JSON_EXTRACT(p_items_json, CONCAT('$[', v_idx, '].observacionesEntrega')))), '')
        END;

        IF v_id_recurso IS NULL OR v_id_recurso < 1 OR v_cantidad IS NULL OR v_cantidad < 1 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Cada ítem del préstamo debe indicar recurso y cantidad >= 1.';
        END IF;

        IF EXISTS (SELECT 1 FROM detalle_prestamo WHERE id_prestamo = p_id_prestamo AND id_recurso = v_id_recurso) THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede repetir el mismo recurso dos veces dentro del mismo préstamo.';
        END IF;

        SET v_rec_custodio = NULL;
        SELECT r.id_custodio, r.cantidad_disponible, eo.codigo, eo.permite_prestamo, r.activo, r.nombre
        INTO v_rec_custodio, v_rec_disp, v_rec_op, v_rec_permite, v_rec_activo, v_rec_nombre
        FROM recursos r
        INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
        WHERE r.id_recurso = v_id_recurso
        FOR UPDATE;

        IF v_rec_custodio IS NULL OR v_rec_activo = 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Uno de los recursos seleccionados no existe o fue dado de baja.';
        END IF;

        IF v_rol_custodio = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_autoriza THEN
            SET v_msg = LEFT(CONCAT('No está autorizado para prestar "', v_rec_nombre, '" porque pertenece a otro custodio.'), 128);
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
        END IF;

        IF v_rec_permite = 0 OR v_rec_op <> 'DISPONIBLE' OR v_rec_disp < v_cantidad THEN
            SET v_msg = LEFT(CONCAT('Stock insuficiente o no disponible: "', v_rec_nombre, '" (disp: ', v_rec_disp, ').'), 128);
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = v_msg;
        END IF;

        SELECT id_estado_fisico INTO v_id_estado_fis_entrega
        FROM estados_fisicos
        WHERE codigo = IFNULL(NULLIF(TRIM(v_estado_fis_entrega), ''), 'OPTIMO')
        LIMIT 1;

        IF v_id_estado_fis_entrega IS NULL THEN
            SELECT id_estado_fisico INTO v_id_estado_fis_entrega FROM estados_fisicos WHERE codigo = 'OPTIMO' LIMIT 1;
        END IF;

        INSERT INTO detalle_prestamo (
            id_prestamo, id_recurso, cantidad_prestada, cantidad_devuelta,
            id_estado_fisico_entrega, accesorios_verificados_entrega, observaciones_entrega, devuelto
        ) VALUES (
            p_id_prestamo,
            v_id_recurso,
            v_cantidad,
            0,
            v_id_estado_fis_entrega,
            v_acc_verificados,
            NULLIF(TRIM(v_obs_entrega), ''),
            0
        );

        SET v_nueva_disp = v_rec_disp - v_cantidad;
        UPDATE recursos
        SET
            cantidad_disponible = v_nueva_disp,
            id_estado_operativo = IF(v_nueva_disp = 0, v_id_op_prestado, v_id_op_disponible)
        WHERE id_recurso = v_id_recurso;

        SET v_idx = v_idx + 1;
    END WHILE;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_prestamo_devolver_item $$
CREATE PROCEDURE sp_prestamo_devolver_item(
    IN p_id_detalle INT,
    IN p_id_custodio_recibe INT,
    IN p_cantidad_devuelta INT,
    IN p_estado_fisico_devolucion VARCHAR(20),
    IN p_accesorios_verificados TINYINT,
    IN p_observaciones_devolucion VARCHAR(500),
    IN p_registrar_incidencia TINYINT,
    IN p_tipo_incidencia VARCHAR(30),
    IN p_severidad VARCHAR(20),
    IN p_descripcion_incidencia VARCHAR(500),
    IN p_accion_inventario VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2)
)
BEGIN
    DECLARE v_rol_custodio VARCHAR(30);
    DECLARE v_id_prestamo INT;
    DECLARE v_estado_prestamo VARCHAR(30);
    DECLARE v_id_recurso INT;
    DECLARE v_cant_prestada INT;
    DECLARE v_ya_devuelto TINYINT;
    DECLARE v_fecha_limite DATETIME;
    DECLARE v_id_solicitante INT;
    DECLARE v_id_docente_resp INT;
    DECLARE v_id_responsable_final INT;

    DECLARE v_rec_custodio INT;
    DECLARE v_rec_total INT;
    DECLARE v_rec_disp INT;
    DECLARE v_rec_activo TINYINT DEFAULT 1;
    DECLARE v_id_op_ant INT;
    DECLARE v_id_fis_ant INT;

    DECLARE v_id_fis_dev INT;
    DECLARE v_id_tipo_retraso INT;
    DECLARE v_id_tipo_rep INT;
    DECLARE v_id_incidencia_nueva INT;

    DECLARE v_accion_norm VARCHAR(30);
    DECLARE v_unidades_baja INT DEFAULT 0;
    DECLARE v_unidades_sanas INT DEFAULT 0;
    DECLARE v_faltantes INT DEFAULT 0;
    DECLARE v_nueva_disp INT;
    DECLARE v_nuevo_total INT;
    DECLARE v_nuevo_op_cod VARCHAR(30);
    DECLARE v_id_nuevo_op INT;
    DECLARE v_id_nuevo_fis INT;
    DECLARE v_nuevo_activo TINYINT DEFAULT 1;
    DECLARE v_pendientes INT DEFAULT 0;
    DECLARE v_total_incidencias_prestamo INT DEFAULT 0;
    DECLARE v_retraso_min INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_custodio
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_recibe AND c.activo = 1;

    IF v_rol_custodio IS NULL OR v_rol_custodio = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para recibir devoluciones.';
    END IF;

    SELECT
        dp.id_prestamo, p.estado_prestamo, dp.id_recurso, dp.cantidad_prestada, dp.devuelto,
        p.fecha_hora_limite, p.id_solicitante, p.id_docente_responsable
    INTO
        v_id_prestamo, v_estado_prestamo, v_id_recurso, v_cant_prestada, v_ya_devuelto,
        v_fecha_limite, v_id_solicitante, v_id_docente_resp
    FROM detalle_prestamo dp
    INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
    WHERE dp.id_detalle = p_id_detalle
    FOR UPDATE;

    IF v_id_prestamo IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Detalle de préstamo no encontrado.';
    END IF;

    IF v_estado_prestamo NOT IN ('ACTIVO', 'VENCIDO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden devolver ítems de préstamos activos o vencidos.';
    END IF;

    IF v_ya_devuelto = 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Este ítem ya fue devuelto previamente.';
    END IF;

    SELECT id_custodio, cantidad_total, cantidad_disponible, activo, id_estado_operativo, id_estado_fisico
    INTO v_rec_custodio, v_rec_total, v_rec_disp, v_rec_activo, v_id_op_ant, v_id_fis_ant
    FROM recursos
    WHERE id_recurso = v_id_recurso
    FOR UPDATE;

    IF v_rol_custodio = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_recibe THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Acceso denegado: solo el custodio responsable del recurso o Jefatura puede validar su devolución.';
    END IF;

    IF p_cantidad_devuelta IS NULL OR p_cantidad_devuelta < 0 OR p_cantidad_devuelta > v_cant_prestada THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'La cantidad devuelta debe estar entre 0 y la cantidad prestada.';
    END IF;

    IF p_cantidad_devuelta < v_cant_prestada AND IFNULL(p_registrar_incidencia, 0) = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Si devuelve una cantidad menor a la prestada debe registrar la incidencia correspondiente.';
    END IF;

    SET v_accion_norm = UPPER(TRIM(IFNULL(NULLIF(TRIM(p_accion_inventario), ''), 'NINGUNA')));

    SELECT id_estado_fisico INTO v_id_fis_dev
    FROM estados_fisicos
    WHERE codigo = TRIM(p_estado_fisico_devolucion)
    LIMIT 1;

    IF v_id_fis_dev IS NULL THEN
        SET v_id_fis_dev = v_id_fis_ant;
    END IF;

    SET v_id_responsable_final = v_id_solicitante;

    UPDATE detalle_prestamo
    SET
        cantidad_devuelta = p_cantidad_devuelta,
        id_estado_fisico_devolucion = v_id_fis_dev,
        accesorios_verificados_devolucion = IFNULL(p_accesorios_verificados, 1),
        observaciones_devolucion = NULLIF(TRIM(p_observaciones_devolucion), ''),
        devuelto = 1,
        fecha_devolucion_item = NOW()
    WHERE id_detalle = p_id_detalle;

    SET v_retraso_min = TIMESTAMPDIFF(MINUTE, v_fecha_limite, NOW());
    IF v_retraso_min > 0 THEN
        SELECT id_tipo_incidencia INTO v_id_tipo_retraso
        FROM tipos_incidencia
        WHERE codigo = 'RETRASO_DEVOLUCION'
        LIMIT 1;

        INSERT INTO incidencias (
            id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
            id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
            estado_incidencia, fecha_reporte, fecha_resolucion
        ) VALUES (
            v_id_prestamo, p_id_detalle, v_id_recurso, v_id_responsable_final, p_id_custodio_recibe,
            v_id_tipo_retraso,
            IF(v_retraso_min > 180, 'MODERADA', 'LEVE'),
            CONCAT('Devolución fuera de horario límite con ', v_retraso_min, ' minuto(s) de retraso.'),
            'NINGUNA',
            'NINGUNA',
            'RESUELTA',
            NOW(),
            NOW()
        );
        SET v_id_incidencia_nueva = LAST_INSERT_ID();
        INSERT INTO seguimiento_incidencias (
            id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario
        ) VALUES (
            v_id_incidencia_nueva, p_id_custodio_recibe, NULL, 'RESUELTA',
            CONCAT('Retraso registrado automáticamente al devolver el recurso (', v_retraso_min, ' min).')
        );
    END IF;

    IF IFNULL(p_registrar_incidencia, 0) = 1 THEN
        SELECT id_tipo_incidencia INTO v_id_tipo_rep
        FROM tipos_incidencia
        WHERE codigo = IFNULL(NULLIF(TRIM(p_tipo_incidencia), ''), 'DANO_FISICO')
        LIMIT 1;

        IF v_id_tipo_rep IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de incidencia no válido en catálogo.';
        END IF;

        INSERT INTO incidencias (
            id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
            id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
            monto_estimado, estado_incidencia, fecha_reporte
        ) VALUES (
            v_id_prestamo,
            p_id_detalle,
            v_id_recurso,
            v_id_responsable_final,
            p_id_custodio_recibe,
            v_id_tipo_rep,
            UPPER(TRIM(IFNULL(NULLIF(TRIM(p_severidad), ''), 'MODERADA'))),
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Novedad detectada durante inspección física de devolución.'),
            v_accion_norm,
            UPPER(TRIM(IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), 'REPOSICION'))),
            p_monto_estimado,
            'ABIERTA',
            NOW()
        );
        SET v_id_incidencia_nueva = LAST_INSERT_ID();
        INSERT INTO seguimiento_incidencias (
            id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
        ) VALUES (
            v_id_incidencia_nueva, p_id_custodio_recibe, NULL, 'ABIERTA',
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Incidencia reportada en devolución física'),
            p_monto_estimado
        );
    END IF;

    SET v_nuevo_total = v_rec_total;
    SET v_nueva_disp = LEAST(v_rec_total, v_rec_disp + p_cantidad_devuelta);
    SET v_nuevo_op_cod = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO');
    SET v_nuevo_activo = v_rec_activo;
    SET v_id_nuevo_fis = IF(v_rec_total > 1 AND v_nueva_disp > 0 AND UPPER(TRIM(IFNULL(p_estado_fisico_devolucion, ''))) = 'DANADO',
                            v_id_fis_ant, v_id_fis_dev);

    IF IFNULL(p_registrar_incidencia, 0) = 1 AND v_accion_norm = 'ENVIAR_REPARACION' THEN
        IF v_rec_total = 1 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'EN_REPARACION';
        ELSE
            SET v_nueva_disp = v_rec_disp;
            IF v_nueva_disp = 0 THEN
                SET v_nuevo_op_cod = 'EN_REPARACION';
            END IF;
        END IF;

        INSERT INTO mantenimientos_recurso (
            id_recurso, id_incidencia, id_custodio_responsable,
            tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico, costo_reparacion
        ) VALUES (
            v_id_recurso, v_id_incidencia_nueva, p_id_custodio_recibe,
            'CORRECTIVO', 'EN_PROCESO', NOW(),
            IFNULL(NULLIF(TRIM(p_descripcion_incidencia), ''), 'Daño reportado en devolución de préstamo'),
            p_monto_estimado
        );
    ELSEIF IFNULL(p_registrar_incidencia, 0) = 1 AND v_accion_norm = 'DAR_DE_BAJA' THEN
        SET v_unidades_baja = IF(p_cantidad_devuelta < v_cant_prestada, v_cant_prestada - p_cantidad_devuelta, v_cant_prestada);
        SET v_unidades_sanas = IF(p_cantidad_devuelta < v_cant_prestada, p_cantidad_devuelta, 0);

        IF v_rec_total = 1 OR (v_rec_total - v_unidades_baja) <= 0 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'DADO_DE_BAJA';
            SELECT id_estado_fisico INTO v_id_nuevo_fis FROM estados_fisicos WHERE codigo = 'DANADO' LIMIT 1;
            SET v_nuevo_activo = 0;
        ELSE
            SET v_nuevo_total = GREATEST(1, v_rec_total - v_unidades_baja);
            SET v_nueva_disp = LEAST(v_nuevo_total, v_rec_disp + v_unidades_sanas);
            SET v_nuevo_op_cod = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO');
            IF v_rec_total > 1 AND UPPER(TRIM(IFNULL(p_estado_fisico_devolucion, ''))) = 'DANADO' THEN
                SET v_id_nuevo_fis = v_id_fis_ant;
            END IF;
        END IF;
    ELSEIF p_cantidad_devuelta < v_cant_prestada THEN
        SET v_faltantes = v_cant_prestada - p_cantidad_devuelta;
        IF v_rec_total = 1 OR (v_rec_total - v_faltantes) <= 0 THEN
            SET v_nueva_disp = 0;
            SET v_nuevo_op_cod = 'DADO_DE_BAJA';
            SET v_nuevo_activo = 0;
        ELSE
            SET v_nuevo_total = GREATEST(1, v_rec_total - v_faltantes);
            SET v_nueva_disp = LEAST(v_nuevo_total, v_rec_disp + p_cantidad_devuelta);
            SET v_nuevo_op_cod = IF(v_nueva_disp > 0, 'DISPONIBLE', 'PRESTADO');
        END IF;
    END IF;

    IF v_nuevo_activo = 0 THEN
        SET v_nueva_disp = 0;
        SET v_nuevo_op_cod = 'DADO_DE_BAJA';
    END IF;

    SELECT id_estado_operativo INTO v_id_nuevo_op
    FROM estados_operativos
    WHERE codigo = v_nuevo_op_cod
    LIMIT 1;

    UPDATE recursos
    SET
        cantidad_total = v_nuevo_total,
        cantidad_disponible = v_nueva_disp,
        id_estado_operativo = v_id_nuevo_op,
        id_estado_fisico = v_id_nuevo_fis,
        activo = v_nuevo_activo
    WHERE id_recurso = v_id_recurso;

    IF v_id_op_ant <> v_id_nuevo_op OR v_id_fis_ant <> v_id_nuevo_fis THEN
        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            v_id_recurso, v_id_op_ant, v_id_nuevo_op, v_id_fis_ant, v_id_nuevo_fis,
            CONCAT('Devolución de préstamo #', v_id_prestamo, IF(IFNULL(p_registrar_incidencia, 0) = 1, ' (con incidencia)', '')),
            p_id_custodio_recibe, NOW()
        );
    END IF;

    SELECT COUNT(*) INTO v_pendientes
    FROM detalle_prestamo
    WHERE id_prestamo = v_id_prestamo AND devuelto = 0;

    IF v_pendientes = 0 THEN
        SELECT COUNT(*) INTO v_total_incidencias_prestamo
        FROM incidencias
        WHERE id_prestamo = v_id_prestamo;

        UPDATE prestamos
        SET
            estado_prestamo = IF(v_total_incidencias_prestamo > 0, 'DEVUELTO_CON_INCIDENCIA', 'DEVUELTO'),
            fecha_hora_devolucion_real = NOW()
        WHERE id_prestamo = v_id_prestamo;
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_prestamos_listar $$
CREATE PROCEDURE sp_prestamos_listar(
    IN p_filtro VARCHAR(120),
    IN p_estado_prestamo VARCHAR(30),
    IN p_id_custodio INT
)
BEGIN
    DECLARE v_like VARCHAR(130);
    SET v_like = CONCAT('%', IFNULL(TRIM(p_filtro), ''), '%');

    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        p.id_prestamo,
        p.codigo_prestamo,
        p.id_solicitante,
        sol.tipo_usuario AS solicitante_tipo,
        sol.identificador_institucional AS solicitante_identificador,
        sol.nombre_completo AS solicitante_nombre,
        sol.correo AS solicitante_correo,
        IFNULL(car.nombre, 'Docente / Planta') AS solicitante_carrera,
        p.id_docente_responsable,
        doc.nombre_completo AS docente_responsable_nombre,
        doc.correo AS docente_responsable_correo,
        p.id_custodio_autoriza,
        cus.nombre_completo AS custodio_autoriza_nombre,
        p.fecha_hora_salida,
        p.fecha_hora_limite,
        p.fecha_hora_devolucion_real,
        p.es_excepcion_multidia,
        p.justificacion_excepcion,
        p.proposito,
        p.estado_prestamo,
        p.observaciones_generales,
        (SELECT COUNT(*) FROM detalle_prestamo dp WHERE dp.id_prestamo = p.id_prestamo) AS total_items,
        IF(p.estado_prestamo IN ('ACTIVO', 'VENCIDO'),
           (SELECT COUNT(*) FROM detalle_prestamo dp WHERE dp.id_prestamo = p.id_prestamo AND dp.devuelto = 0),
           0) AS items_pendientes
    FROM prestamos p
    INNER JOIN usuarios_solicitantes sol ON sol.id_usuario = p.id_solicitante
    LEFT JOIN carreras car ON car.id_carrera = sol.id_carrera
    LEFT JOIN usuarios_solicitantes doc ON doc.id_usuario = p.id_docente_responsable
    INNER JOIN custodios cus ON cus.id_custodio = p.id_custodio_autoriza
    WHERE
        (p_estado_prestamo IS NULL OR TRIM(p_estado_prestamo) = '' OR p_estado_prestamo = 'TODOS' OR p.estado_prestamo = p_estado_prestamo)
        AND (
            p_id_custodio IS NULL OR p_id_custodio <= 0
            OR p.id_custodio_autoriza = p_id_custodio
            OR EXISTS (
                SELECT 1 FROM detalle_prestamo dp2
                INNER JOIN recursos r2 ON r2.id_recurso = dp2.id_recurso
                WHERE dp2.id_prestamo = p.id_prestamo AND r2.id_custodio = p_id_custodio
            )
        )
        AND (
            IFNULL(TRIM(p_filtro), '') = ''
            OR p.codigo_prestamo LIKE v_like
            OR sol.nombre_completo LIKE v_like
            OR sol.identificador_institucional LIKE v_like
            OR p.proposito LIKE v_like
            OR IFNULL(doc.nombre_completo, '') LIKE v_like
        )
    ORDER BY
        CASE p.estado_prestamo
            WHEN 'VENCIDO' THEN 1
            WHEN 'ACTIVO' THEN 2
            ELSE 3
        END,
        p.fecha_hora_salida DESC;
END $$

DROP PROCEDURE IF EXISTS sp_prestamo_detalle_listar $$
CREATE PROCEDURE sp_prestamo_detalle_listar(
    IN p_id_prestamo INT
)
BEGIN
    SELECT
        dp.id_detalle,
        dp.id_prestamo,
        dp.id_recurso,
        r.numero_inventario,
        r.nombre AS recurso_nombre,
        cat.nombre AS categoria_nombre,
        r.id_custodio AS id_custodio_recurso,
        cus.nombre_completo AS custodio_recurso_nombre,
        dp.cantidad_prestada,
        dp.cantidad_devuelta,
        ef_ent.codigo AS estado_fisico_entrega,
        dp.accesorios_verificados_entrega,
        dp.observaciones_entrega,
        ef_dev.codigo AS estado_fisico_devolucion,
        dp.accesorios_verificados_devolucion,
        dp.observaciones_devolucion,
        dp.devuelto,
        dp.fecha_devolucion_item
    FROM detalle_prestamo dp
    INNER JOIN estados_fisicos ef_ent ON ef_ent.id_estado_fisico = dp.id_estado_fisico_entrega
    LEFT JOIN estados_fisicos ef_dev ON ef_dev.id_estado_fisico = dp.id_estado_fisico_devolucion
    INNER JOIN recursos r ON r.id_recurso = dp.id_recurso
    INNER JOIN categorias_recurso cat ON cat.id_categoria = r.id_categoria
    INNER JOIN custodios cus ON cus.id_custodio = r.id_custodio
    WHERE dp.id_prestamo = p_id_prestamo
    ORDER BY dp.id_detalle ASC;
END $$

DROP PROCEDURE IF EXISTS sp_prestamo_cancelar $$
CREATE PROCEDURE sp_prestamo_cancelar(
    IN p_id_prestamo INT,
    IN p_id_custodio_ejecuta INT,
    IN p_motivo VARCHAR(300)
)
BEGIN
    DECLARE v_rol_custodio VARCHAR(30);
    DECLARE v_custodio_autoriza INT;
    DECLARE v_estado_actual VARCHAR(30);
    DECLARE v_items_devueltos INT DEFAULT 0;
    DECLARE v_incidencias_asoc INT DEFAULT 0;
    DECLARE v_id_op_disp INT;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SELECT rs.codigo_rol INTO v_rol_custodio
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_ejecuta AND c.activo = 1;

    IF v_rol_custodio IS NULL OR v_rol_custodio = 'AUDITOR' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene permisos para anular préstamos.';
    END IF;

    SELECT id_custodio_autoriza, estado_prestamo
    INTO v_custodio_autoriza, v_estado_actual
    FROM prestamos
    WHERE id_prestamo = p_id_prestamo
    FOR UPDATE;

    IF v_estado_actual IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Préstamo no encontrado.';
    END IF;

    IF v_rol_custodio = 'CUSTODIO' AND v_custodio_autoriza <> p_id_custodio_ejecuta THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo el encargado que autorizó el préstamo o Jefatura puede anularlo.';
    END IF;

    IF v_estado_actual NOT IN ('ACTIVO', 'VENCIDO') THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Solo se pueden anular préstamos en estado ACTIVO o VENCIDO.';
    END IF;

    SELECT COUNT(*) INTO v_items_devueltos
    FROM detalle_prestamo
    WHERE id_prestamo = p_id_prestamo AND devuelto = 1;

    IF v_items_devueltos > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede anular un préstamo que ya tiene recursos devueltos.';
    END IF;

    SELECT COUNT(*) INTO v_incidencias_asoc
    FROM incidencias
    WHERE id_prestamo = p_id_prestamo;

    IF v_incidencias_asoc > 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No se puede anular un préstamo que ya tiene incidencias asociadas.';
    END IF;

    SELECT id_estado_operativo INTO v_id_op_disp
    FROM estados_operativos
    WHERE codigo = 'DISPONIBLE'
    LIMIT 1;

    UPDATE recursos r
    INNER JOIN detalle_prestamo dp ON dp.id_recurso = r.id_recurso
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    SET
        r.cantidad_disponible = IF(r.activo = 1 AND eo.codigo IN ('DISPONIBLE', 'PRESTADO'),
                                   LEAST(r.cantidad_total, r.cantidad_disponible + dp.cantidad_prestada),
                                   r.cantidad_disponible),
        r.id_estado_operativo = IF(r.activo = 1 AND eo.codigo = 'PRESTADO', v_id_op_disp, r.id_estado_operativo)
    WHERE dp.id_prestamo = p_id_prestamo
      AND dp.devuelto = 0;

    UPDATE prestamos
    SET
        estado_prestamo = 'CANCELADO',
        observaciones_generales = LEFT(
            CONCAT(
                IF(observaciones_generales IS NULL OR TRIM(observaciones_generales) = '', '', CONCAT(observaciones_generales, ' | ')),
                'ANULADO: ',
                IFNULL(NULLIF(TRIM(p_motivo), ''), 'Anulación registrada por encargado')
            ),
            500
        )
    WHERE id_prestamo = p_id_prestamo;

    COMMIT;
END $$

-- ============================================================================
-- MÓDULO 4: INCIDENCIAS, SEGUIMIENTO, MANTENIMIENTOS Y SANCIONES
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_incidencias_listar $$
CREATE PROCEDURE sp_incidencias_listar(
    IN p_estado_incidencia VARCHAR(30),
    IN p_tipo_incidencia VARCHAR(30),
    IN p_id_custodio INT
)
BEGIN
    SELECT
        id_incidencia,
        id_prestamo,
        codigo_prestamo,
        id_detalle_prestamo,
        id_recurso,
        numero_inventario,
        recurso_nombre,
        id_custodio_recurso,
        id_responsable_usuario,
        responsable_identificador,
        responsable_nombre,
        responsable_tipo,
        responsable_correo,
        id_custodio_registra,
        custodio_registra_nombre,
        tipo_incidencia,
        severidad,
        descripcion,
        accion_inventario,
        resolucion_requerida,
        monto_estimado,
        estado_incidencia,
        fecha_reporte,
        fecha_resolucion,
        observaciones_resolucion
    FROM vw_incidencias_detalle
    WHERE
        (p_estado_incidencia IS NULL OR TRIM(p_estado_incidencia) = '' OR p_estado_incidencia = 'TODOS' OR estado_incidencia = p_estado_incidencia)
        AND (p_tipo_incidencia IS NULL OR TRIM(p_tipo_incidencia) = '' OR p_tipo_incidencia = 'TODOS' OR tipo_incidencia = p_tipo_incidencia)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio_recurso = p_id_custodio OR id_custodio_registra = p_id_custodio)
    ORDER BY
        CASE estado_incidencia
            WHEN 'ABIERTA' THEN 1
            WHEN 'EN_SEGUIMIENTO' THEN 2
            ELSE 3
        END,
        fecha_reporte DESC;
END $$

DROP PROCEDURE IF EXISTS sp_incidencia_registrar_manual $$
CREATE PROCEDURE sp_incidencia_registrar_manual(
    IN p_id_recurso INT,
    IN p_id_responsable_usuario INT,
    IN p_id_custodio_registra INT,
    IN p_tipo_incidencia VARCHAR(30),
    IN p_severidad VARCHAR(20),
    IN p_descripcion VARCHAR(500),
    IN p_accion_inventario VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2),
    OUT p_id_incidencia INT
)
BEGIN
    DECLARE v_rol VARCHAR(30);
    DECLARE v_rec_custodio INT;
    DECLARE v_rec_activo TINYINT DEFAULT 0;
    DECLARE v_en_prestamo INT DEFAULT 0;
    DECLARE v_id_op_ant INT;
    DECLARE v_id_fis_ant INT;
    DECLARE v_id_op_nvo INT;
    DECLARE v_id_fis_nvo INT;
    DECLARE v_id_tipo_incidencia INT;
    DECLARE v_accion_norm VARCHAR(30);
    DECLARE v_sev_norm VARCHAR(20);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SET v_accion_norm = UPPER(TRIM(IFNULL(NULLIF(TRIM(p_accion_inventario), ''), 'NINGUNA')));
    SET v_sev_norm = UPPER(TRIM(IFNULL(NULLIF(TRIM(p_severidad), ''), 'MODERADA')));

    SELECT rs.codigo_rol INTO v_rol
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_registra AND c.activo = 1;

    SELECT id_custodio, activo, id_estado_operativo, id_estado_fisico
    INTO v_rec_custodio, v_rec_activo, v_id_op_ant, v_id_fis_ant
    FROM recursos WHERE id_recurso = p_id_recurso FOR UPDATE;

    IF v_rec_custodio IS NULL OR v_rec_activo = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Recurso no encontrado o dado de baja.';
    END IF;

    IF v_rol IS NULL OR v_rol = 'AUDITOR' OR (v_rol = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_registra) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para registrar incidencias sobre este recurso.';
    END IF;

    IF v_accion_norm IN ('ENVIAR_REPARACION', 'DAR_DE_BAJA') THEN
        SELECT IFNULL(SUM(dp.cantidad_prestada - dp.cantidad_devuelta), 0)
        INTO v_en_prestamo
        FROM detalle_prestamo dp
        INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
        WHERE dp.id_recurso = p_id_recurso
          AND dp.devuelto = 0
          AND p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

        IF v_en_prestamo > 0 THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El recurso tiene unidades actualmente en préstamo activo. Registre primero su devolución.';
        END IF;
    END IF;

    SELECT id_tipo_incidencia INTO v_id_tipo_incidencia
    FROM tipos_incidencia
    WHERE codigo = TRIM(p_tipo_incidencia)
    LIMIT 1;

    IF v_id_tipo_incidencia IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Tipo de incidencia no válido.';
    END IF;

    INSERT INTO incidencias (
        id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
        id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
        monto_estimado, estado_incidencia, fecha_reporte
    ) VALUES (
        NULL,
        NULL,
        p_id_recurso,
        IF(p_id_responsable_usuario IS NULL OR p_id_responsable_usuario <= 0, NULL, p_id_responsable_usuario),
        p_id_custodio_registra,
        v_id_tipo_incidencia,
        v_sev_norm,
        TRIM(p_descripcion),
        v_accion_norm,
        UPPER(TRIM(IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), 'NINGUNA'))),
        p_monto_estimado,
        'ABIERTA',
        NOW()
    );

    SET p_id_incidencia = LAST_INSERT_ID();

    INSERT INTO seguimiento_incidencias (
        id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
    ) VALUES (
        p_id_incidencia, p_id_custodio_registra, NULL, 'ABIERTA', TRIM(p_descripcion), p_monto_estimado
    );

    IF v_accion_norm IN ('ENVIAR_REPARACION', 'DAR_DE_BAJA') THEN
        SELECT id_estado_operativo INTO v_id_op_nvo
        FROM estados_operativos
        WHERE codigo = IF(v_accion_norm = 'DAR_DE_BAJA', 'DADO_DE_BAJA', 'EN_REPARACION')
        LIMIT 1;

        IF v_accion_norm = 'DAR_DE_BAJA' THEN
            SELECT id_estado_fisico INTO v_id_fis_nvo FROM estados_fisicos WHERE codigo = 'DANADO' LIMIT 1;
        ELSE
            SET v_id_fis_nvo = v_id_fis_ant;
        END IF;

        UPDATE recursos
        SET
            id_estado_operativo = v_id_op_nvo,
            id_estado_fisico = v_id_fis_nvo,
            cantidad_disponible = 0,
            activo = IF(v_accion_norm = 'DAR_DE_BAJA', 0, 1)
        WHERE id_recurso = p_id_recurso;

        INSERT INTO historial_estado_recurso (
            id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
            id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
        ) VALUES (
            p_id_recurso, v_id_op_ant, v_id_op_nvo, v_id_fis_ant, v_id_fis_nvo,
            CONCAT('Incidencia #', p_id_incidencia, ': ', LEFT(TRIM(p_descripcion), 200)),
            p_id_custodio_registra, NOW()
        );

        IF v_accion_norm = 'ENVIAR_REPARACION' THEN
            INSERT INTO mantenimientos_recurso (
                id_recurso, id_incidencia, id_custodio_responsable,
                tipo_mantenimiento, estado_mantenimiento, fecha_ingreso, diagnostico, costo_reparacion
            ) VALUES (
                p_id_recurso, p_id_incidencia, p_id_custodio_registra,
                'CORRECTIVO', 'EN_PROCESO', NOW(), LEFT(TRIM(p_descripcion), 500), p_monto_estimado
            );
        END IF;
    END IF;

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_incidencia_resolver $$
CREATE PROCEDURE sp_incidencia_resolver(
    IN p_id_incidencia INT,
    IN p_id_custodio_resuelve INT,
    IN p_nuevo_estado VARCHAR(30),
    IN p_resolucion_requerida VARCHAR(30),
    IN p_monto_estimado DECIMAL(10, 2),
    IN p_observaciones_resolucion VARCHAR(500),
    IN p_restaurar_recurso_disponible TINYINT
)
BEGIN
    DECLARE v_rol VARCHAR(30);
    DECLARE v_id_recurso INT;
    DECLARE v_rec_custodio INT;
    DECLARE v_rec_activo TINYINT DEFAULT 1;
    DECLARE v_estado_inc_ant VARCHAR(30);
    DECLARE v_accion_inc VARCHAR(30);
    DECLARE v_id_op_ant INT;
    DECLARE v_op_ant_cod VARCHAR(30);
    DECLARE v_id_fis_ant INT;
    DECLARE v_id_op_disp INT;
    DECLARE v_id_op_prest INT;
    DECLARE v_id_op_nuevo INT;
    DECLARE v_id_fis_bueno INT;
    DECLARE v_rec_total INT;
    DECLARE v_en_prestamo INT DEFAULT 0;
    DECLARE v_otras_rep INT DEFAULT 0;
    DECLARE v_nueva_disp INT DEFAULT 0;
    DECLARE v_estado_norm VARCHAR(30);

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    SET v_estado_norm = UPPER(TRIM(IFNULL(p_nuevo_estado, '')));

    SELECT rs.codigo_rol INTO v_rol
    FROM custodios c
    INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
    WHERE c.id_custodio = p_id_custodio_resuelve AND c.activo = 1;

    SELECT i.id_recurso, i.estado_incidencia, i.accion_inventario,
           r.id_custodio, r.activo, r.id_estado_operativo, eo.codigo, r.id_estado_fisico, r.cantidad_total
    INTO v_id_recurso, v_estado_inc_ant, v_accion_inc,
         v_rec_custodio, v_rec_activo, v_id_op_ant, v_op_ant_cod, v_id_fis_ant, v_rec_total
    FROM incidencias i
    INNER JOIN recursos r ON r.id_recurso = i.id_recurso
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    WHERE i.id_incidencia = p_id_incidencia
    FOR UPDATE;

    IF v_id_recurso IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Incidencia no encontrada.';
    END IF;

    IF v_rol IS NULL OR v_rol = 'AUDITOR' OR (v_rol = 'CUSTODIO' AND v_rec_custodio <> p_id_custodio_resuelve) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'No tiene autorización para resolver incidencias de este recurso.';
    END IF;

    UPDATE incidencias
    SET
        estado_incidencia = v_estado_norm,
        resolucion_requerida = IFNULL(NULLIF(TRIM(p_resolucion_requerida), ''), resolucion_requerida),
        monto_estimado = p_monto_estimado,
        observaciones_resolucion = NULLIF(TRIM(p_observaciones_resolucion), ''),
        fecha_resolucion = IF(v_estado_norm = 'RESUELTA', NOW(), NULL)
    WHERE id_incidencia = p_id_incidencia;

    INSERT INTO seguimiento_incidencias (
        id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado
    ) VALUES (
        p_id_incidencia,
        p_id_custodio_resuelve,
        v_estado_inc_ant,
        v_estado_norm,
        IFNULL(NULLIF(TRIM(p_observaciones_resolucion), ''), CONCAT('Actualización de incidencia a estado ', v_estado_norm)),
        p_monto_estimado
    );

    IF IFNULL(p_restaurar_recurso_disponible, 0) = 1
       AND v_estado_norm = 'RESUELTA'
       AND (v_op_ant_cod = 'EN_REPARACION' OR v_accion_inc = 'ENVIAR_REPARACION') THEN

        UPDATE mantenimientos_recurso
        SET
            estado_mantenimiento = 'COMPLETADO',
            fecha_egreso = NOW(),
            trabajo_realizado = IFNULL(NULLIF(TRIM(p_observaciones_resolucion), ''), 'Mantenimiento completado y recurso habilitado'),
            costo_reparacion = IFNULL(p_monto_estimado, costo_reparacion)
        WHERE id_recurso = v_id_recurso
          AND estado_mantenimiento = 'EN_PROCESO'
          AND (id_incidencia = p_id_incidencia OR id_incidencia IS NULL);

        SELECT COUNT(*) INTO v_otras_rep
        FROM incidencias
        WHERE id_recurso = v_id_recurso
          AND id_incidencia <> p_id_incidencia
          AND estado_incidencia <> 'RESUELTA'
          AND accion_inventario = 'ENVIAR_REPARACION';

        IF v_rec_activo = 1 AND v_otras_rep = 0 THEN
            SELECT IFNULL(SUM(dp.cantidad_prestada - dp.cantidad_devuelta), 0)
            INTO v_en_prestamo
            FROM detalle_prestamo dp
            INNER JOIN prestamos p ON p.id_prestamo = dp.id_prestamo
            WHERE dp.id_recurso = v_id_recurso
              AND dp.devuelto = 0
              AND p.estado_prestamo IN ('ACTIVO', 'VENCIDO');

            SET v_nueva_disp = GREATEST(0, v_rec_total - v_en_prestamo);
            SELECT id_estado_operativo INTO v_id_op_disp FROM estados_operativos WHERE codigo = 'DISPONIBLE' LIMIT 1;
            SELECT id_estado_operativo INTO v_id_op_prest FROM estados_operativos WHERE codigo = 'PRESTADO' LIMIT 1;
            SELECT id_estado_fisico INTO v_id_fis_bueno FROM estados_fisicos WHERE codigo = 'BUENO' LIMIT 1;
            SET v_id_op_nuevo = IF(v_nueva_disp > 0, v_id_op_disp, v_id_op_prest);

            UPDATE recursos
            SET
                id_estado_operativo = v_id_op_nuevo,
                id_estado_fisico = v_id_fis_bueno,
                cantidad_disponible = v_nueva_disp,
                activo = 1
            WHERE id_recurso = v_id_recurso;

            INSERT INTO historial_estado_recurso (
                id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
                id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
            ) VALUES (
                v_id_recurso, v_id_op_ant, v_id_op_nuevo, v_id_fis_ant, v_id_fis_bueno,
                CONCAT('Recurso reparado y reincorporado al resolver incidencia #', p_id_incidencia),
                p_id_custodio_resuelve, NOW()
            );
        END IF;
    END IF;

    COMMIT;
END $$

-- ============================================================================
-- MÓDULO 5: DASHBOARD, CONSULTAS EN TIEMPO REAL Y AUDITORÍAS
-- ============================================================================

DROP PROCEDURE IF EXISTS sp_dashboard_resumen $$
CREATE PROCEDURE sp_dashboard_resumen(
    IN p_id_custodio INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'DISPONIBLE' AND r.activo = 1 AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_disponibles,
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'PRESTADO' AND r.activo = 1 AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_prestados,
        (SELECT COUNT(*) FROM recursos r INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo WHERE eo.codigo = 'EN_REPARACION' AND r.activo = 1 AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS recursos_reparacion,
        (SELECT COUNT(*) FROM prestamos p WHERE p.estado_prestamo = 'ACTIVO' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR p.id_custodio_autoriza = p_id_custodio OR EXISTS (SELECT 1 FROM detalle_prestamo dp2 INNER JOIN recursos r2 ON r2.id_recurso = dp2.id_recurso WHERE dp2.id_prestamo = p.id_prestamo AND r2.id_custodio = p_id_custodio))) AS prestamos_activos,
        (SELECT COUNT(*) FROM prestamos p WHERE p.estado_prestamo = 'VENCIDO' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR p.id_custodio_autoriza = p_id_custodio OR EXISTS (SELECT 1 FROM detalle_prestamo dp2 INNER JOIN recursos r2 ON r2.id_recurso = dp2.id_recurso WHERE dp2.id_prestamo = p.id_prestamo AND r2.id_custodio = p_id_custodio))) AS prestamos_vencidos,
        (SELECT COUNT(*) FROM incidencias i INNER JOIN recursos r ON r.id_recurso = i.id_recurso WHERE i.estado_incidencia <> 'RESUELTA' AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR r.id_custodio = p_id_custodio)) AS incidencias_abiertas;
END $$

DROP PROCEDURE IF EXISTS sp_reporte_disponibilidad_por_custodio $$
CREATE PROCEDURE sp_reporte_disponibilidad_por_custodio(
    IN p_id_categoria INT,
    IN p_id_custodio INT
)
BEGIN
    SELECT
        id_recurso,
        numero_inventario,
        nombre,
        categoria_nombre,
        custodio_nombre,
        custodio_area,
        es_kit,
        cantidad_total,
        cantidad_disponible,
        estado_fisico,
        estado_operativo,
        ubicacion,
        imagen_ruta
    FROM vw_inventario_completo
    WHERE
        activo = 1
        AND (p_id_categoria IS NULL OR p_id_categoria <= 0 OR id_categoria = p_id_categoria)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio = p_id_custodio)
    ORDER BY custodio_nombre ASC, categoria_nombre ASC, nombre ASC;
END $$

DROP PROCEDURE IF EXISTS sp_reporte_prestamos_activos_quien_tiene $$
CREATE PROCEDURE sp_reporte_prestamos_activos_quien_tiene(
    IN p_solo_vencidos TINYINT,
    IN p_id_custodio INT
)
BEGIN
    UPDATE prestamos
    SET estado_prestamo = 'VENCIDO'
    WHERE estado_prestamo = 'ACTIVO'
      AND fecha_hora_limite < NOW();

    SELECT
        id_prestamo,
        codigo_prestamo,
        estado_prestamo,
        fecha_hora_salida,
        fecha_hora_limite,
        esta_vencido,
        minutos_retraso,
        solicitante_tipo,
        solicitante_identificador,
        solicitante_nombre,
        solicitante_carrera,
        docente_responsable_nombre,
        numero_inventario,
        recurso_nombre,
        categoria_nombre,
        custodio_recurso_nombre,
        cantidad_prestada,
        estado_fisico_entrega
    FROM vw_prestamos_activos_detalle
    WHERE
        devuelto = 0
        AND (IFNULL(p_solo_vencidos, 0) = 0 OR esta_vencido = 1)
        AND (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio_recurso = p_id_custodio OR id_custodio_autoriza = p_id_custodio)
    ORDER BY esta_vencido DESC, fecha_hora_limite ASC;
END $$

DROP PROCEDURE IF EXISTS sp_reporte_auditoria_inventario $$
CREATE PROCEDURE sp_reporte_auditoria_inventario(
    IN p_id_custodio INT,
    IN p_estado_operativo VARCHAR(30)
)
BEGIN
    SELECT
        id_recurso,
        numero_inventario,
        nombre,
        categoria_nombre,
        custodio_nombre,
        custodio_area,
        cantidad_total,
        cantidad_disponible,
        estado_fisico,
        estado_operativo,
        ubicacion,
        fecha_adquisicion,
        vida_util_meses,
        meses_uso_actual,
        observaciones_fisicas
    FROM vw_inventario_completo
    WHERE
        (p_id_custodio IS NULL OR p_id_custodio <= 0 OR id_custodio = p_id_custodio)
        AND (p_estado_operativo IS NULL OR TRIM(p_estado_operativo) = '' OR p_estado_operativo = 'TODOS' OR estado_operativo = p_estado_operativo)
    ORDER BY numero_inventario ASC;
END $$

DROP PROCEDURE IF EXISTS sp_auditoria_registrar_levantamiento $$
CREATE PROCEDURE sp_auditoria_registrar_levantamiento(
    IN p_auditor_nombre VARCHAR(120),
    IN p_origen_comision VARCHAR(120),
    IN p_id_custodio_responsable INT,
    IN p_observaciones VARCHAR(500),
    OUT p_id_auditoria INT,
    OUT p_codigo_auditoria VARCHAR(30)
)
BEGIN
    DECLARE v_total_verificados INT DEFAULT 0;
    DECLARE v_total_novedades INT DEFAULT 0;
    DECLARE v_rol_resp VARCHAR(30);
    DECLARE v_scope_custodio INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    IF IFNULL(TRIM(p_auditor_nombre), '') = '' OR IFNULL(TRIM(p_origen_comision), '') = '' THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El nombre del auditor responsable y la unidad/comisión son obligatorios.';
    END IF;

    IF p_id_custodio_responsable IS NOT NULL AND p_id_custodio_responsable > 0 THEN
        SELECT rs.codigo_rol INTO v_rol_resp
        FROM custodios c
        INNER JOIN roles_sistema rs ON rs.id_rol = c.id_rol
        WHERE c.id_custodio = p_id_custodio_responsable AND c.activo = 1
        LIMIT 1;

        IF v_rol_resp IS NULL THEN
            SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'El custodio responsable indicado no existe o está inactivo.';
        END IF;

        IF v_rol_resp = 'CUSTODIO' THEN
            SET v_scope_custodio = p_id_custodio_responsable;
        ELSE
            SET v_scope_custodio = 0;
        END IF;
    END IF;

    SELECT COUNT(*) INTO v_total_verificados
    FROM recursos
    WHERE activo = 1
      AND (v_scope_custodio <= 0 OR id_custodio = v_scope_custodio);

    SELECT COUNT(*) INTO v_total_novedades
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = r.id_estado_fisico
    WHERE r.activo = 1
      AND (v_scope_custodio <= 0 OR r.id_custodio = v_scope_custodio)
      AND (eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'));

    SET p_codigo_auditoria = CONCAT('AUD-', DATE_FORMAT(NOW(), '%Y%m%d%H%i%s'), '-', LPAD(FLOOR(RAND() * 10000), 4, '0'));

    INSERT INTO auditorias_inventario (
        codigo_auditoria, fecha_auditoria, auditor_nombre, origen_comision,
        id_custodio_responsable, total_recursos_verificados, total_con_novedades, observaciones
    ) VALUES (
        p_codigo_auditoria,
        NOW(),
        TRIM(p_auditor_nombre),
        TRIM(p_origen_comision),
        IF(p_id_custodio_responsable IS NULL OR p_id_custodio_responsable <= 0, NULL, p_id_custodio_responsable),
        v_total_verificados,
        v_total_novedades,
        NULLIF(TRIM(p_observaciones), '')
    );

    SET p_id_auditoria = LAST_INSERT_ID();
    SET p_codigo_auditoria = CONCAT('AUD-', DATE_FORMAT(NOW(), '%Y%m%d'), '-', LPAD(p_id_auditoria, 4, '0'));
    UPDATE auditorias_inventario SET codigo_auditoria = p_codigo_auditoria WHERE id_auditoria = p_id_auditoria;

    INSERT INTO detalle_auditoria_inventario (
        id_auditoria, id_recurso, id_estado_fisico_verificado, id_estado_operativo_verificado,
        ubicacion_verificada, con_novedad, observacion_hallazgo
    )
    SELECT
        p_id_auditoria,
        r.id_recurso,
        r.id_estado_fisico,
        r.id_estado_operativo,
        ub.nombre_ubicacion,
        IF(eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'), 1, 0),
        IF(eo.codigo IN ('EN_REPARACION', 'DADO_DE_BAJA') OR ef.codigo IN ('DESGASTE', 'DANADO'),
           LEFT(IFNULL(r.observaciones_fisicas, 'Con novedad de mantenimiento o desgaste'), 300),
           'Verificado conforme en inventario')
    FROM recursos r
    INNER JOIN estados_operativos eo ON eo.id_estado_operativo = r.id_estado_operativo
    INNER JOIN estados_fisicos ef ON ef.id_estado_fisico = r.id_estado_fisico
    LEFT JOIN ubicaciones_fisicas ub ON ub.id_ubicacion = r.id_ubicacion
    WHERE r.activo = 1
      AND (v_scope_custodio <= 0 OR r.id_custodio = v_scope_custodio);

    COMMIT;
END $$

DROP PROCEDURE IF EXISTS sp_auditorias_listar $$
CREATE PROCEDURE sp_auditorias_listar()
BEGIN
    SELECT
        a.id_auditoria,
        a.codigo_auditoria,
        a.fecha_auditoria,
        a.auditor_nombre,
        a.origen_comision,
        a.id_custodio_responsable,
        IFNULL(c.nombre_completo, 'Todos los custodios') AS custodio_nombre,
        a.total_recursos_verificados,
        a.total_con_novedades,
        a.observaciones
    FROM auditorias_inventario a
    LEFT JOIN custodios c ON c.id_custodio = a.id_custodio_responsable
    ORDER BY a.fecha_auditoria DESC;
END $$

DELIMITER ;


-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (WireCore) - UNAH Choluteca
-- Archivo: 04_seed_data.sql
-- Modo: Encargado Único (Ph.D. Wilson) + Préstamos exclusivos a Estudiantes UNAH
-- Conserva las 25 tablas normalizadas (3FN / BCNF) y las 14 fotos reales
-- ============================================================================

USE lab_unah_choluteca;

-- 1. Facultades universitarias
INSERT INTO facultades (codigo_facultad, nombre, activo) VALUES
('FAC-ING', 'Facultad de Ingeniería', 1),
('FAC-CEE', 'Facultad de Ciencias Económicas, Administrativas y Contables', 1);

-- 2. Carreras universitarias (UNAH Campus Choluteca)
INSERT INTO carreras (id_facultad, codigo_carrera, nombre, es_carrera_sistemas, activo) VALUES
(1, 'ISC', 'Ingeniería en Sistemas Computacionales', 1, 1),
(1, 'IAG', 'Ingeniería Agroindustrial', 0, 1),
(2, 'ADE', 'Administración de Empresas', 0, 1),
(2, 'CIN', 'Comercio Internacional', 0, 1),
(2, 'CPB', 'Contaduría Pública', 0, 1);

-- 3. Roles y privilegios del sistema
INSERT INTO roles_sistema (codigo_rol, nombre_rol, descripcion, puede_operar, puede_override_bloqueo, alcance_global) VALUES
('JEFE_LABORATORIO', 'Encargado Único / Jefatura', 'Control total del laboratorio, autorización de préstamos, inventario, estudiantes, incidencias y reportes.', 1, 1, 1),
('CUSTODIO', 'Custodio Auxiliar', 'Gestión delegada de inventario y préstamos bajo su área asignada.', 1, 0, 0),
('AUDITOR', 'Auditor Institucional', 'Solo consulta de reportes, trazabilidad y registro de actas de levantamiento físico.', 0, 0, 1);

-- 4. Áreas físicas del laboratorio (UNAH Choluteca)
INSERT INTO areas_laboratorio (codigo_area, nombre_area, edificio, descripcion, activo) VALUES
('AREA-GEN', 'Laboratorios de Informática, Redes, IoT e Innovación', 'Campus Choluteca · Edificio A/B', 'Coordinación centralizada de equipos de red, kits, sensores, servidores, pantallas y mobiliario.', 1),
('AREA-IOT', 'IoT, Sensores y Kits de Clase', 'Edificio A - Lab 2', 'Módulos de microcontroladores ESP32/Arduino, actuadores y kits de robótica e IoT.', 1),
('AREA-INN', 'Televisores y Pantallas - Área de Innovación', 'Edificio B - Innovación', 'Pantallas móviles 4K/UHD y equipamiento audiovisual para defensas y talleres.', 1);

-- 5. Encargado Único del Sistema (Ph.D. Wilson Octavio Villanueva Castillo)
-- Credencial única activa:
--   wilson / Lab123!  (JEFE_LABORATORIO — Control total del laboratorio y autorizaciones)
INSERT INTO custodios (
    codigo_empleado, nombre_completo, cargo, id_area, id_rol, correo,
    usuario_login, password_hash, password_salt, activo
) VALUES
(
    'EMP-1002',
    'Ph.D. Wilson Octavio Villanueva Castillo',
    'Encargado Único de Laboratorios e Inventario',
    1,
    1,
    'wilson.villanueva@unah.edu.hn',
    'wilson',
    SHA2(CONCAT('b2c3d4e5f60718293a4b5c6d7e8f90a1', 'Lab123!'), 256),
    'b2c3d4e5f60718293a4b5c6d7e8f90a1',
    1
);

-- 6. Estudiantes solicitantes (UNAH Campus Choluteca · No. Cuenta 11 dígitos · Tel. Honduras 8 dígitos)
INSERT INTO usuarios_solicitantes (
    tipo_usuario, identificador_institucional, nombre_completo, id_carrera, correo, telefono, activo
) VALUES
('ESTUDIANTE', '20232000145', 'Carlos Eduardo Mendoza', 1, 'carlos.mendoza@unah.hn', '9845-1122', 1),
('ESTUDIANTE', '20222000891', 'María Fernanda López', 1, 'maria.lopez@unah.hn', '9912-3344', 1),
('ESTUDIANTE', '20242000312', 'José Alejandro Ramos', 2, 'jose.ramos@unah.hn', '9701-5566', 1),
('ESTUDIANTE', '20232000774', 'Sofía Alejandra Turcios', 4, 'sofia.turcios@unah.hn', '9520-7788', 1),
('ESTUDIANTE', '20252000418', 'Diego Fernando Ordoñez', 1, 'diego.ordonez@unah.hn', '8842-6190', 1),
('ESTUDIANTE', '20242000625', 'Valeria Nicole Espinal', 3, 'valeria.espinal@unah.hn', '3319-4820', 1);

-- 7. Categorías de recursos
INSERT INTO categorias_recurso (nombre, descripcion, activo) VALUES
('Equipo de Redes', 'Switches, routers, puntos de acceso y cables de red.', 1),
('Kits de Herramientas', 'Paquetes de herramientas para prácticas de redes y mantenimiento.', 1),
('IoT y Sensores', 'Placas microcontroladoras, sensores y módulos de Internet de las Cosas.', 1),
('Computadoras y Servidores', 'Estaciones de trabajo, laptops y servidores de laboratorio.', 1),
('Pantallas y Audiovisual', 'Televisores/pantallas con rack móvil y equipo de proyección.', 1),
('Mobiliario y Equipo de Oficina', 'Mesas técnicas, sillas ergonómicas, atriles, pizarras móviles y equipo de oficina del laboratorio.', 1);

-- 8. Fabricantes de hardware
INSERT INTO fabricantes (nombre, pais_origen, activo) VALUES
('Cisco Systems', 'Estados Unidos', 1),
('TP-Link', 'China', 1),
('Dell Technologies', 'Estados Unidos', 1),
('HP Inc.', 'Estados Unidos', 1),
('Espressif / Kit UNAH', 'China / Honduras', 1),
('Arduino', 'Italia', 1),
('Samsung Electronics', 'Corea del Sur', 1),
('LG Electronics', 'Corea del Sur', 1),
('Infraestructura y Herramientas UNAH', 'Honduras', 1);

-- 9. Ubicaciones físicas dentro de las áreas
INSERT INTO ubicaciones_fisicas (id_area, codigo_ubicacion, nombre_ubicacion, tipo_espacio, activo) VALUES
(1, 'UB-RACK-RED', 'Rack Principal Lab Redes', 'Gabinete Rack', 1),
(1, 'UB-GAV-B02', 'Gaveta B-02 Lab Redes', 'Gaveta', 1),
(1, 'UB-EST-A01', 'Estante A-01 Lab Redes', 'Estantería', 1),
(1, 'UB-SRV-01', 'Cuarto de Servidores', 'Sala Técnica', 1),
(1, 'UB-GAB-LAB1', 'Gabinete Seguridad Lab 1', 'Gabinete', 1),
(1, 'UB-EDIF-A2', 'Edificio A - Planta Alta', 'Aula Laboratorio', 1),
(1, 'UB-TALLER', 'Taller de Mantenimiento', 'Taller Técnico', 1),
(2, 'UB-IOT-LAB2', 'Gabinete IoT - Lab 2', 'Gabinete', 1),
(2, 'UB-IOT-03', 'Gaveta IoT-03', 'Gaveta', 1),
(3, 'UB-INNOV', 'Área de Innovación Estudiantil', 'Sala de Innovación', 1);

-- 10. Estados físicos de conservación
INSERT INTO estados_fisicos (codigo, nombre, nivel_deterioro) VALUES
('OPTIMO', 'Óptimo', 0),
('BUENO', 'Bueno', 1),
('DESGASTE', 'Desgaste Normal', 2),
('DANADO', 'Dañado', 3);

-- 11. Estados operativos del inventario
INSERT INTO estados_operativos (codigo, nombre, permite_prestamo) VALUES
('DISPONIBLE', 'Disponible', 1),
('PRESTADO', 'Prestado', 0),
('EN_REPARACION', 'En Reparación', 0),
('DADO_DE_BAJA', 'Dado de Baja', 0);

-- 12. Inventario maestro de recursos (14 bienes administrados por Ph.D. Wilson Villanueva)
INSERT INTO recursos (
    numero_inventario, nombre, modelo, descripcion, id_categoria, id_fabricante, id_custodio, id_ubicacion,
    es_kit, cantidad_total, cantidad_disponible, id_estado_fisico, id_estado_operativo,
    fecha_adquisicion, vida_util_meses, observaciones_fisicas, activo
) VALUES
('UNAH-CH-RED-001', 'Switch Cisco Catalyst 2960-X', 'WS-C2960X-24TS-L', 'Switch administrable de 24 puertos Gigabit Ethernet', 1, 1, 1, 1, 0, 4, 3, 1, 1, '2024-03-15', 72, 'Incluye cable de poder AC', 1),
('UNAH-CH-RED-002', 'Router Cisco ISR 4321', 'ISR4321/K9', 'Router modular para prácticas de enrutamiento WAN/LAN', 1, 1, 1, 1, 0, 2, 2, 2, 1, '2023-08-10', 72, 'Leve desgaste en pintura superior', 1),
('UNAH-CH-RED-003', 'Cable Patch Cord UTP Cat6 (2m)', 'Cat6 Snagless UTP 2m', 'Cables de red certificados para interconexión en prácticas', 1, 9, 1, 2, 0, 30, 27, 2, 1, '2025-01-20', 36, 'Revisar pestillo RJ45 en entrega/devolución', 1),
('UNAH-CH-KIT-001', 'Kit de Herramientas de Redes #1', 'Estuche Cableado Estructurado Pro', 'Kit completo para ponchado y diagnóstico de cableado estructurado', 2, 9, 1, 3, 1, 1, 1, 1, 1, '2025-02-05', 48, 'Estuche rígido completo', 1),
('UNAH-CH-KIT-002', 'Kit de Herramientas de Redes #2', 'Kit Diagnóstico Red + Multímetro', 'Kit secundario para prácticas de cableado en campo', 2, 9, 1, 3, 1, 1, 0, 2, 2, '2024-06-12', 48, 'Tester con marca leve en esquina', 1),
('UNAH-CH-SRV-001', 'Servidor Dell PowerEdge T340', 'PowerEdge T340 Torre', 'Servidor torre para virtualización y prácticas de Bases de Datos / Redes', 4, 3, 1, 4, 0, 1, 1, 1, 1, '2024-05-01', 60, 'Sin novedades físicas', 1),
('UNAH-CH-CMP-001', 'Computadora Portátil HP ProBook 450', 'HP ProBook 450 G10', 'Laptop i7 16GB RAM para prácticas especiales y presentaciones', 4, 4, 1, 5, 0, 3, 3, 2, 1, '2024-02-10', 48, 'Incluye cargador original', 1),
('UNAH-CH-MOB-001', 'Mesa de Trabajo Técnica con Regleta', 'Mesa Modular Lab 1.60m', 'Mesa metálica reforzada con superficie antiestática y canaleta para prácticas y oficina', 6, 9, 1, 6, 0, 4, 4, 1, 1, '2024-04-10', 96, 'Superficie y patas niveladoras en buen estado', 1),
('UNAH-CH-RED-004', 'Switch TP-Link 16 Puertos', 'TL-SG1016D Gigabit', 'Switch no administrable de escritorio', 1, 2, 1, 7, 0, 1, 0, 4, 3, '2021-11-05', 60, 'Puerto 4 y fuente de poder en revisión', 1),
('UNAH-CH-IOT-001', 'Kit IoT ESP32 y Sensores #1', 'ESP32 DevKit V1 + DHT22 Kit', 'Kit completo de desarrollo IoT para prácticas de sistemas embebidos', 3, 5, 1, 8, 1, 1, 1, 1, 1, '2025-04-10', 36, 'Caja organizadora transparente sellada', 1),
('UNAH-CH-IOT-002', 'Kit IoT Arduino Mega + Actuadores #2', 'Arduino Mega 2560 Rev3 Kit', 'Kit de sensores ambientales, relés y pantalla LCD', 3, 6, 1, 8, 1, 1, 0, 2, 2, '2024-09-18', 36, 'Protoboard con desgaste normal por uso', 1),
('UNAH-CH-IOT-003', 'Sensor Ultrasónico HC-SR04 (Lote)', 'HC-SR04 40kHz', 'Sensores de distancia ultrasónicos para proyectos IoT', 3, 9, 1, 9, 0, 10, 10, 1, 1, '2025-05-01', 24, 'Pines rectos verificados', 1),
('UNAH-CH-TV-001', 'Smart TV Samsung 55" con Rack Móvil', 'Samsung Crystal UHD 55" + Rack', 'Televisor 4K sobre pedestal metálico con ruedas y regleta', 5, 7, 1, 10, 1, 1, 1, 1, 1, '2024-07-22', 60, 'Control remoto y cable HDMI incluidos', 1),
('UNAH-CH-TV-002', 'Smart TV LG 50" con Rack Móvil', 'LG UHD 50" + Rack Móvil', 'Televisor para defensa de proyectos y talleres de innovación', 5, 8, 1, 10, 1, 1, 1, 2, 1, '2023-10-12', 60, 'Pequeño rayón en base del rack', 1);

-- 13. Galería de imágenes reales de cada equipo / modelo / kit registrado
INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio) VALUES
(1,  'imagenes_recursos/UNAH-CH-RED-001.png', 'Switch Cisco Catalyst 2960-X 24P Gigabit', 1, 1, 1),
(2,  'imagenes_recursos/UNAH-CH-RED-002.png', 'Router Cisco ISR 4321 Modular', 1, 1, 1),
(3,  'imagenes_recursos/UNAH-CH-RED-003.png', 'Cables Patch Cord UTP Cat6 2m', 1, 1, 1),
(4,  'imagenes_recursos/UNAH-CH-KIT-001.png', 'Kit de Herramientas de Redes #1', 1, 1, 1),
(5,  'imagenes_recursos/UNAH-CH-KIT-002.png', 'Kit de Herramientas de Redes #2 + Multímetro', 1, 1, 1),
(6,  'imagenes_recursos/UNAH-CH-SRV-001.png', 'Servidor Torre Dell PowerEdge T340', 1, 1, 1),
(7,  'imagenes_recursos/UNAH-CH-CMP-001.png', 'Portátil HP ProBook 450 + Cargador', 1, 1, 1),
(9,  'imagenes_recursos/UNAH-CH-RED-004.png', 'Switch TP-Link TL-SG1016D 16 Puertos', 1, 1, 1),
(10, 'imagenes_recursos/UNAH-CH-IOT-001.png', 'Kit IoT ESP32 DevKit + Sensores DHT22', 1, 1, 1),
(11, 'imagenes_recursos/UNAH-CH-IOT-002.png', 'Arduino Mega 2560 Rev3 + Actuadores', 1, 1, 1),
(12, 'imagenes_recursos/UNAH-CH-IOT-003.png', 'Sensor Ultrasónico HC-SR04', 1, 1, 1),
(13, 'imagenes_recursos/UNAH-CH-TV-001.png', 'Smart TV Samsung 55" Crystal UHD', 1, 1, 1),
(14, 'imagenes_recursos/UNAH-CH-TV-002.png', 'Smart TV LG 50" en Rack Móvil', 1, 1, 1);

-- 14. Catálogo maestro de accesorios y componentes reutilizables
INSERT INTO catalogo_accesorios (nombre, tipo_accesorio, es_consumible, activo) VALUES
('Ponchadora RJ45/RJ11 profesional', 'Herramienta Manual', 0, 1),
('Tester de cableado UTP con remoto', 'Instrumento de Diagnóstico', 0, 1),
('Pelacables rotativo', 'Herramienta Manual', 0, 1),
('Juego de destornilladores de precisión', 'Herramienta Manual', 0, 1),
('Ponchadora RJ45', 'Herramienta Manual', 0, 1),
('Tester de red UTP', 'Instrumento de Diagnóstico', 0, 1),
('Multímetro digital', 'Instrumento de Medición', 0, 1),
('Placa ESP32 DevKit V1', 'Microcontrolador', 0, 1),
('Sensor de temperatura y humedad DHT22', 'Sensor Ambiental', 0, 1),
('Protoboard 830 puntos + 40 jumpers', 'Prototipado', 0, 1),
('Placa Arduino Mega 2560', 'Microcontrolador', 0, 1),
('Módulo Relé 4 canales + Sensor PIR', 'Actuador y Sensor', 0, 1),
('Televisor Samsung 55" 4K', 'Pantalla', 0, 1),
('Rack metálico móvil con freno', 'Mobiliario Técnico', 0, 1),
('Control remoto + Cable HDMI 3m + Regleta', 'Accesorios Audiovisuales', 0, 1),
('Televisor LG 50" UHD', 'Pantalla', 0, 1),
('Rack metálico móvil + Cable HDMI 3m', 'Mobiliario y Cableado', 0, 1);

-- 15. Relación M:N de componentes incluidos en cada kit
INSERT INTO kit_componentes (id_recurso, id_accesorio, cantidad_incluida, observaciones) VALUES
(4,  1, 1, 'Mango azul sin holguras'),
(4,  2, 1, 'Incluye batería 9V'),
(4,  3, 1, 'Cuchilla en buen estado'),
(4,  4, 6, 'Estuche completo'),
(5,  5, 1, 'Operativa'),
(5,  6, 1, 'Marca leve en carcasa'),
(5,  7, 1, 'Con puntas roja y negra'),
(10, 8, 2, 'Con cable micro-USB'),
(10, 9, 2, 'Con resistencias pull-up'),
(10, 10, 1, 'Completo'),
(11, 11, 1, 'Con cable USB tipo B'),
(11, 12, 2, 'Probados antes de guardar'),
(13, 13, 1, 'Pantalla sin píxeles muertos'),
(13, 14, 1, '4 ruedas operativas'),
(13, 15, 1, 'Accesorios obligatorios'),
(14, 16, 1, 'Operativo'),
(14, 17, 1, 'Base con rayón previo');

-- 16. Políticas de préstamo parametrizadas por categoría
INSERT INTO politicas_prestamo (id_categoria, horas_maximas_estandar, permite_excepcion_multidia, requiere_verificacion_accesorios, observaciones) VALUES
(1, 8, 1, 1, 'Equipos de red para jornada académica o prácticas autorizadas multi-día.'),
(2, 6, 1, 1, 'Verificar ponchadora, tester y juego completo de piezas al entregar y recibir.'),
(3, 12, 1, 1, 'Placas y sensores requieren revisión de pines y módulos completos.'),
(4, 8, 1, 1, 'Laptops y servidores requieren cargador o cables de alimentación verificados.'),
(5, 6, 1, 1, 'Pantallas con rack incluyen control remoto, HDMI y regleta obligatorios.'),
(6, 8, 1, 0, 'Verificar integridad estructural, patas, ruedas y superficies del mobiliario y equipo de oficina.');

-- 17. Préstamos de ejemplo (exclusivos a estudiantes, autorizados por Ph.D. Wilson)
INSERT INTO prestamos (
    codigo_prestamo, id_solicitante, id_docente_responsable, id_custodio_autoriza,
    fecha_hora_salida, fecha_hora_limite, fecha_hora_devolucion_real,
    es_excepcion_multidia, justificacion_excepcion, proposito, estado_prestamo, observaciones_generales
) VALUES
(
    'PR-20261204-0001',
    1,
    NULL,
    1,
    DATE_SUB(NOW(), INTERVAL 1 HOUR),
    DATE_ADD(NOW(), INTERVAL 2 HOUR),
    NULL,
    0,
    NULL,
    'Práctica de configuración VLAN y trunking en Redes I',
    'ACTIVO',
    'Entrega verificada por Ph.D. Wilson en jornada de la tarde'
),
(
    'PR-20261202-0002',
    3,
    NULL,
    1,
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY),
    NULL,
    0,
    NULL,
    'Prototipo de monitoreo ambiental para proyecto de asignatura',
    'VENCIDO',
    'Préstamo estudiantil vencido pendiente de retorno'
),
(
    'PR-20261128-0003',
    2,
    NULL,
    1,
    DATE_SUB(NOW(), INTERVAL 6 DAY),
    DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 3 HOUR,
    DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 3 HOUR,
    0,
    NULL,
    'Presentación de proyecto final en Área de Innovación',
    'DEVUELTO',
    'Devuelto puntualmente sin daños'
);

-- 18. Detalles de los préstamos (1=OPTIMO, 2=BUENO)
INSERT INTO detalle_prestamo (
    id_prestamo, id_recurso, cantidad_prestada, cantidad_devuelta,
    id_estado_fisico_entrega, accesorios_verificados_entrega, observaciones_entrega,
    id_estado_fisico_devolucion, accesorios_verificados_devolucion, observaciones_devolucion,
    devuelto, fecha_devolucion_item
) VALUES
(1, 1, 1, 0, 1, 1, 'Switch con cable de poder AC', NULL, NULL, NULL, 0, NULL),
(1, 3, 3, 0, 2, 1, '3 cables UTP Cat6 verificados', NULL, NULL, NULL, 0, NULL),
(1, 5, 1, 0, 2, 1, 'Kit #2 completo; tester ya presentaba marca leve en esquina', NULL, NULL, NULL, 0, NULL),
(2, 11, 1, 0, 2, 1, 'Kit Arduino Mega completo con cable USB', NULL, NULL, NULL, 0, NULL),
(3, 13, 1, 1, 1, 1, 'TV + rack + control + HDMI completos', 1, 1, 'Entregado completo y en perfecto estado', 1, DATE_SUB(NOW(), INTERVAL 6 DAY) + INTERVAL 3 HOUR);

-- 19. Catálogo de tipos de incidencia
INSERT INTO tipos_incidencia (codigo, nombre, bloquea_prestamos, descripcion) VALUES
('RETRASO_DEVOLUCION', 'Retraso en Devolución', 1, 'Entrega posterior a la fecha y hora límite acordada.'),
('DANO_FISICO', 'Daño Físico al Recurso', 1, 'Golpe, fractura, cortocircuito o daño atribuible al uso en préstamo.'),
('FALLA_DESGASTE', 'Falla Técnica o Desgaste Natural', 1, 'Desperfecto derivado de antigüedad o vida útil del equipo.'),
('EXTRAVIO_PERDIDA', 'Extravío o Pérdida', 1, 'Faltante parcial o pérdida total del recurso o componente de kit.');

-- 20. Incidencias de ejemplo (1 abierta, 1 resuelta)
INSERT INTO incidencias (
    id_prestamo, id_detalle_prestamo, id_recurso, id_responsable_usuario, id_custodio_registra,
    id_tipo_incidencia, severidad, descripcion, accion_inventario, resolucion_requerida,
    monto_estimado, estado_incidencia, fecha_reporte, fecha_resolucion, observaciones_resolucion
) VALUES
(
    NULL, NULL, 9, NULL, 1,
    3, 'MODERADA',
    'Falla intermitente en fuente de alimentación y puerto 4 por desgaste de vida útil.',
    'ENVIAR_REPARACION', 'REPARACION_INTERNA',
    850.00, 'ABIERTA', DATE_SUB(NOW(), INTERVAL 3 DAY), NULL, NULL
),
(
    3, 5, 14, 2, 1,
    1, 'LEVE',
    'Retraso menor de 15 minutos en traslado del rack tras evento.',
    'NINGUNA', 'NINGUNA',
    0.00, 'RESUELTA', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY),
    'Aclarado con la estudiante, sin daños al equipo.'
);

-- 21. Bitácora de seguimiento de incidencias
INSERT INTO seguimiento_incidencias (id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado, fecha_evento) VALUES
(1, 1, NULL, 'ABIERTA', 'Switch TP-Link 16P retirado de rack y trasladado al taller de mantenimiento.', 850.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 1, NULL, 'ABIERTA', 'Notificado retraso de 15 minutos al finalizar defensa estudiantil.', 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(2, 1, 'ABIERTA', 'RESUELTA', 'Rack devuelto completo sin novedades.', 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY));

-- 22. Mantenimiento técnico activo derivado de la incidencia #1
INSERT INTO mantenimientos_recurso (
    id_recurso, id_incidencia, id_custodio_responsable, tipo_mantenimiento, estado_mantenimiento,
    fecha_ingreso, fecha_egreso, diagnostico, trabajo_realizado, costo_reparacion
) VALUES
(
    9, 1, 1, 'CORRECTIVO', 'EN_PROCESO',
    DATE_SUB(NOW(), INTERVAL 3 DAY), NULL,
    'Falla en fuente interna 12V y pérdida de enlace en puerto Ethernet 4.',
    'En espera de revisión electrónica y reemplazo de capacitores en fuente.',
    850.00
);

-- 23. Registro adicional en historial de estado
INSERT INTO historial_estado_recurso (
    id_recurso, id_estado_operativo_anterior, id_estado_operativo_nuevo,
    id_estado_fisico_anterior, id_estado_fisico_nuevo, motivo, id_custodio, fecha_cambio
) VALUES
(9, 1, 3, 2, 4, 'Enviado a taller por falla en puerto 4 y fuente de poder (Incidencia #1)', 1, DATE_SUB(NOW(), INTERVAL 3 DAY));

-- 24. Encabezado de auditoría inicial
INSERT INTO auditorias_inventario (
    codigo_auditoria, fecha_auditoria, auditor_nombre, origen_comision,
    id_custodio_responsable, total_recursos_verificados, total_con_novedades, observaciones
) VALUES (
    'AUD-20261120-0001',
    DATE_SUB(NOW(), INTERVAL 14 DAY),
    'Ph.D. Wilson Octavio Villanueva Castillo',
    'Control Interno - UNAH Campus Choluteca',
    1,
    14,
    1,
    'Levantamiento inicial de inventario bajo gestión única; un switch reportado en taller de mantenimiento.'
);

-- 25. Detalle normalizado de la auditoría inicial sobre los 14 recursos
INSERT INTO detalle_auditoria_inventario (
    id_auditoria, id_recurso, id_estado_fisico_verificado, id_estado_operativo_verificado,
    ubicacion_verificada, con_novedad, observacion_hallazgo
)
SELECT
    1,
    r.id_recurso,
    r.id_estado_fisico,
    r.id_estado_operativo,
    ub.nombre_ubicacion,
    IF(r.id_recurso = 9, 1, 0),
    IF(r.id_recurso = 9, 'Puerto 4 y fuente en revisión en Taller de Mantenimiento', 'Verificado físicamente conforme en inventario')
FROM recursos r
LEFT JOIN ubicaciones_fisicas ub ON ub.id_ubicacion = r.id_ubicacion
ORDER BY r.id_recurso ASC;


