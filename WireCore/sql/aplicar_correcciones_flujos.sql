-- ============================================================================
-- Migración de correcciones de flujos e integridad - WireCore UNAH Choluteca
-- Idempotente (reemplaza triggers de validación y los 31 procedimientos almacenados)
-- ============================================================================

USE lab_unah_choluteca;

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
