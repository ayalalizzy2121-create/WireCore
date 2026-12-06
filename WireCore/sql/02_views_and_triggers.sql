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
