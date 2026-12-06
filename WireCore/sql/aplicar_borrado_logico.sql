-- ============================================================================
-- Migración no destructiva: Borrado lógico estricto en WireCore (UNAH Choluteca)
-- Ejecute este script en MySQL Workbench si ya tiene datos cargados en lab_unah_choluteca.
-- ============================================================================

USE lab_unah_choluteca;

SET @col_existe := (
    SELECT COUNT(*)
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'kit_componentes'
      AND COLUMN_NAME = 'activo'
);
SET @sql_add_col := IF(
    @col_existe = 0,
    'ALTER TABLE kit_componentes ADD COLUMN activo TINYINT(1) NOT NULL DEFAULT 1 AFTER observaciones',
    'SELECT 1'
);
PREPARE stmt_add_col FROM @sql_add_col;
EXECUTE stmt_add_col;
DEALLOCATE PREPARE stmt_add_col;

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

DELIMITER $$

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

    UPDATE usuarios_solicitantes
    SET
        tipo_usuario = 'ESTUDIANTE',
        identificador_institucional = TRIM(p_identificador),
        nombre_completo = TRIM(p_nombre_completo),
        id_carrera = p_id_carrera,
        correo = NULLIF(TRIM(p_correo), ''),
        telefono = NULLIF(TRIM(p_telefono), ''),
        activo = IFNULL(p_activo, 1)
    WHERE id_usuario = p_id_usuario;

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

DELIMITER ;
