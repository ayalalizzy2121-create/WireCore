-- ============================================================================
-- Sistema de Gestión de Préstamos de Laboratorio (Wire Core) - UNAH Choluteca
-- Archivo: 04_seed_data.sql
-- Datos iniciales completos y normalizados para las 25 tablas del modelo 3FN/BCNF
-- ============================================================================

USE lab_unah_choluteca;

-- 1. Facultades universitarias
INSERT INTO facultades (codigo_facultad, nombre, activo) VALUES
('FAC-ING', 'Facultad de Ingeniería', 1),
('FAC-CEE', 'Facultad de Ciencias Económicas, Administrativas y Contables', 1);

-- 2. Carreras universitarias
INSERT INTO carreras (id_facultad, codigo_carrera, nombre, es_carrera_sistemas, activo) VALUES
(1, 'ISC', 'Ingeniería en Sistemas', 1, 1),
(1, 'IND', 'Ingeniería Industrial', 0, 1),
(2, 'ADE', 'Administración de Empresas', 0, 1),
(2, 'CIN', 'Comercio Internacional', 0, 1),
(2, 'CPB', 'Contaduría Pública', 0, 1);

-- 3. Roles y privilegios del sistema
INSERT INTO roles_sistema (codigo_rol, nombre_rol, descripcion, puede_operar, puede_override_bloqueo, alcance_global) VALUES
('JEFE_LABORATORIO', 'Jefe de Laboratorio', 'Supervisión global, administración de inventario, préstamos y excepciones de bloqueo.', 1, 1, 1),
('CUSTODIO', 'Custodio de Área', 'Gestión descentralizada de préstamos, devoluciones, inventario e incidencias bajo su custodia.', 1, 0, 0),
('AUDITOR', 'Auditor Institucional', 'Solo consulta de reportes, trazabilidad y registro de actas de levantamiento físico.', 0, 0, 1);

-- 4. Áreas físicas del laboratorio
INSERT INTO areas_laboratorio (codigo_area, nombre_area, edificio, descripcion, activo) VALUES
('AREA-RED', 'Laboratorios de Informática y Equipo de Redes', 'Edificio A - Planta Alta', 'Laboratorios de docencia, cableado estructurado, switching, routing y servidores.', 1),
('AREA-IOT', 'IoT, Sensores y Kits de Clase', 'Edificio A - Lab 2', 'Módulos de microcontroladores ESP32/Arduino, actuadores y kits de robótica e IoT.', 1),
('AREA-INN', 'Televisores y Pantallas - Área de Innovación', 'Edificio B - Innovación', 'Pantallas móviles 4K/UHD y equipamiento audiovisual para defensas y talleres.', 1),
('AREA-AUD', 'Administración Local / Tegucigalpa', 'Bienes Nacionales UNAH', 'Comisión encargada de auditoría de inventario y control patrimonial.', 1);

-- 5. Custodios y personal autorizado (contraseñas con sal + SHA-256)
-- Credenciales:
--   dorian    / Admin123!  (JEFE_LABORATORIO)
--   wilson    / Lab123!    (CUSTODIO - IoT, sensores y kits)
--   victor    / Lab123!    (CUSTODIO - Televisores / Innovación)
--   auditoria / Audit123!  (AUDITOR - Comisión Tegucigalpa / Local)
INSERT INTO custodios (
    codigo_empleado, nombre_completo, cargo, id_area, id_rol, correo,
    usuario_login, password_hash, password_salt, activo
) VALUES
(
    'EMP-1001',
    'Ing. Dorian',
    'Jefe / Encargado de Laboratorios y Redes',
    1,
    1,
    'dorian.lab@unah.edu.hn',
    'dorian',
    SHA2(CONCAT('a1b2c3d4e5f60718293a4b5c6d7e8f90', 'Admin123!'), 256),
    'a1b2c3d4e5f60718293a4b5c6d7e8f90',
    1
),
(
    'EMP-1002',
    'Ph.D. Wilson Octavio Villanueva Castillo',
    'Docente / Técnico Custodio',
    2,
    2,
    'wilson.villanueva@unah.edu.hn',
    'wilson',
    SHA2(CONCAT('b2c3d4e5f60718293a4b5c6d7e8f90a1', 'Lab123!'), 256),
    'b2c3d4e5f60718293a4b5c6d7e8f90a1',
    1
),
(
    'EMP-1003',
    'Lic. Víctor',
    'Responsable de Área de Innovación',
    3,
    2,
    'victor.innovacion@unah.edu.hn',
    'victor',
    SHA2(CONCAT('c3d4e5f60718293a4b5c6d7e8f90a1b2', 'Lab123!'), 256),
    'c3d4e5f60718293a4b5c6d7e8f90a1b2',
    1
),
(
    'EMP-9001',
    'Comisión de Auditoría UNAH',
    'Auditor de Bienes Nacionales',
    4,
    3,
    'auditoria.bienes@unah.edu.hn',
    'auditoria',
    SHA2(CONCAT('d4e5f60718293a4b5c6d7e8f90a1b2c3', 'Audit123!'), 256),
    'd4e5f60718293a4b5c6d7e8f90a1b2c3',
    1
);

-- 6. Usuarios internos solicitantes (Estudiantes con No. Cuenta UNAH y Docentes con Código Empleado)
INSERT INTO usuarios_solicitantes (
    tipo_usuario, identificador_institucional, nombre_completo, id_carrera, correo, telefono, activo
) VALUES
('ESTUDIANTE', '20232000145', 'Carlos Eduardo Mendoza', 1, 'carlos.mendoza@unah.hn', '9845-1122', 1),
('ESTUDIANTE', '20222000891', 'María Fernanda López', 1, 'maria.lopez@unah.hn', '9912-3344', 1),
('ESTUDIANTE', '20242000312', 'José Alejandro Ramos', 2, 'jose.ramos@unah.hn', '9701-5566', 1),
('ESTUDIANTE', '20232000774', 'Sofía Alejandra Turcios', 4, 'sofia.turcios@unah.hn', '9520-7788', 1),
('DOCENTE', 'DOC-0412', 'Ing. Roberto Carlos Hernández', NULL, 'roberto.hernandez@unah.edu.hn', '9800-1001', 1),
('DOCENTE', 'DOC-0518', 'Lic. Karla Patricia Aguilar', NULL, 'karla.aguilar@unah.edu.hn', '9800-1002', 1);

-- 7. Categorías de recursos
INSERT INTO categorias_recurso (nombre, descripcion, activo) VALUES
('Equipo de Redes', 'Switches, routers, puntos de acceso y cables de red.', 1),
('Kits de Herramientas', 'Paquetes de herramientas para prácticas de redes y mantenimiento.', 1),
('IoT y Sensores', 'Placas microcontroladoras, sensores y módulos de Internet de las Cosas.', 1),
('Computadoras y Servidores', 'Estaciones de trabajo, laptops y servidores de laboratorio.', 1),
('Pantallas y Audiovisual', 'Televisores/pantallas con rack móvil y equipo de proyección.', 1),
('Espacios de Laboratorio', 'Aulas y laboratorios físicos asignados para prácticas o proyectos.', 1);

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

-- 12. Inventario maestro de recursos (14 bienes representativos de todos los custodios)
INSERT INTO recursos (
    numero_inventario, nombre, modelo, descripcion, id_categoria, id_fabricante, id_custodio, id_ubicacion,
    es_kit, cantidad_total, cantidad_disponible, id_estado_fisico, id_estado_operativo,
    fecha_adquisicion, vida_util_meses, observaciones_fisicas, activo
) VALUES
-- Ing. Dorian (Redes, Computadoras, Servidores, Espacios, Kits de Redes)
('UNAH-CH-RED-001', 'Switch Cisco Catalyst 2960-X', 'WS-C2960X-24TS-L', 'Switch administrable de 24 puertos Gigabit Ethernet', 1, 1, 1, 1, 0, 4, 3, 1, 1, '2024-03-15', 72, 'Incluye cable de poder AC', 1),
('UNAH-CH-RED-002', 'Router Cisco ISR 4321', 'ISR4321/K9', 'Router modular para prácticas de enrutamiento WAN/LAN', 1, 1, 1, 1, 0, 2, 2, 2, 1, '2023-08-10', 72, 'Leve desgaste en pintura superior', 1),
('UNAH-CH-RED-003', 'Cable Patch Cord UTP Cat6 (2m)', 'Cat6 Snagless UTP 2m', 'Cables de red certificados para interconexión en prácticas', 1, 9, 1, 2, 0, 30, 27, 2, 1, '2025-01-20', 36, 'Revisar pestillo RJ45 en entrega/devolución', 1),
('UNAH-CH-KIT-001', 'Kit de Herramientas de Redes #1', 'Estuche Cableado Estructurado Pro', 'Kit completo para ponchado y diagnóstico de cableado estructurado', 2, 9, 1, 3, 1, 1, 1, 1, 1, '2025-02-05', 48, 'Estuche rígido completo', 1),
('UNAH-CH-KIT-002', 'Kit de Herramientas de Redes #2', 'Kit Diagnóstico Red + Multímetro', 'Kit secundario para prácticas de cableado en campo', 2, 9, 1, 3, 1, 1, 0, 2, 2, '2024-06-12', 48, 'Tester con marca leve en esquina', 1),
('UNAH-CH-SRV-001', 'Servidor Dell PowerEdge T340', 'PowerEdge T340 Torre', 'Servidor torre para virtualización y prácticas de Bases de Datos / Redes', 4, 3, 1, 4, 0, 1, 1, 1, 1, '2024-05-01', 60, 'Sin novedades físicas', 1),
('UNAH-CH-CMP-001', 'Computadora Portátil HP ProBook 450', 'HP ProBook 450 G10', 'Laptop i7 16GB RAM para prácticas especiales y presentaciones', 4, 4, 1, 5, 0, 3, 3, 2, 1, '2024-02-10', 48, 'Incluye cargador original', 1),
('UNAH-CH-ESP-001', 'Laboratorio de Redes e Informática 1', 'Aula LRI-1 (24 Estaciones)', 'Espacio físico con 24 estaciones de trabajo y proyector', 6, 9, 1, 6, 0, 1, 1, 1, 1, '2022-01-15', 120, 'Aire acondicionado revisado', 1),
('UNAH-CH-RED-004', 'Switch TP-Link 16 Puertos', 'TL-SG1016D Gigabit', 'Switch no administrable de escritorio', 1, 2, 1, 7, 0, 1, 0, 4, 3, '2021-11-05', 60, 'Puerto 4 y fuente de poder en revisión', 1),

-- Ph.D. Wilson Villanueva (IoT, Sensores y Kits de Clase)
('UNAH-CH-IOT-001', 'Kit IoT ESP32 y Sensores #1', 'ESP32 DevKit V1 + DHT22 Kit', 'Kit completo de desarrollo IoT para prácticas de sistemas embebidos', 3, 5, 2, 8, 1, 1, 1, 1, 1, '2025-04-10', 36, 'Caja organizadora transparente sellada', 1),
('UNAH-CH-IOT-002', 'Kit IoT Arduino Mega + Actuadores #2', 'Arduino Mega 2560 Rev3 Kit', 'Kit de sensores ambientales, relés y pantalla LCD', 3, 6, 2, 8, 1, 1, 0, 2, 2, '2024-09-18', 36, 'Protoboard con desgaste normal por uso', 1),
('UNAH-CH-IOT-003', 'Sensor Ultrasónico HC-SR04 (Lote)', 'HC-SR04 40kHz', 'Sensores de distancia ultrasónicos para proyectos IoT', 3, 9, 2, 9, 0, 10, 10, 1, 1, '2025-05-01', 24, 'Pines rectos verificados', 1),

-- Lic. Víctor (Televisores / Área de Innovación)
('UNAH-CH-TV-001', 'Smart TV Samsung 55" con Rack Móvil', 'Samsung Crystal UHD 55" + Rack', 'Televisor 4K sobre pedestal metálico con ruedas y regleta', 5, 7, 3, 10, 1, 1, 1, 1, 1, '2024-07-22', 60, 'Control remoto y cable HDMI incluidos', 1),
('UNAH-CH-TV-002', 'Smart TV LG 50" con Rack Móvil', 'LG UHD 50" + Rack Móvil', 'Televisor para defensa de proyectos y talleres de innovación', 5, 8, 3, 10, 1, 1, 1, 2, 1, '2023-10-12', 60, 'Pequeño rayón en base del rack', 1);

-- 13. Galería de imágenes reales de cada equipo / modelo / kit / espacio registrado
INSERT INTO recurso_imagenes (id_recurso, ruta_archivo, titulo, es_principal, orden_visual, id_custodio_subio) VALUES
(1,  'imagenes_recursos/UNAH-CH-RED-001.png', 'Switch Cisco Catalyst 2960-X 24P Gigabit', 1, 1, 1),
(2,  'imagenes_recursos/UNAH-CH-RED-002.png', 'Router Cisco ISR 4321 Modular', 1, 1, 1),
(3,  'imagenes_recursos/UNAH-CH-RED-003.png', 'Cables Patch Cord UTP Cat6 2m', 1, 1, 1),
(4,  'imagenes_recursos/UNAH-CH-KIT-001.png', 'Kit de Herramientas de Redes #1', 1, 1, 1),
(5,  'imagenes_recursos/UNAH-CH-KIT-002.png', 'Kit de Herramientas de Redes #2 + Multímetro', 1, 1, 1),
(6,  'imagenes_recursos/UNAH-CH-SRV-001.png', 'Servidor Torre Dell PowerEdge T340', 1, 1, 1),
(7,  'imagenes_recursos/UNAH-CH-CMP-001.png', 'Portátil HP ProBook 450 + Cargador', 1, 1, 1),
(8,  'imagenes_recursos/UNAH-CH-ESP-001.png', 'Laboratorio de Redes e Informática 1', 1, 1, 1),
(9,  'imagenes_recursos/UNAH-CH-RED-004.png', 'Switch TP-Link TL-SG1016D 16 Puertos', 1, 1, 1),
(10, 'imagenes_recursos/UNAH-CH-IOT-001.png', 'Kit IoT ESP32 DevKit + Sensores DHT22', 1, 1, 2),
(11, 'imagenes_recursos/UNAH-CH-IOT-002.png', 'Arduino Mega 2560 Rev3 + Actuadores', 1, 1, 2),
(12, 'imagenes_recursos/UNAH-CH-IOT-003.png', 'Sensor Ultrasónico HC-SR04', 1, 1, 2),
(13, 'imagenes_recursos/UNAH-CH-TV-001.png', 'Smart TV Samsung 55" en Rack Móvil', 1, 1, 3),
(14, 'imagenes_recursos/UNAH-CH-TV-002.png', 'Smart TV LG 50" en Rack Móvil', 1, 1, 3);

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
(6, 4, 0, 0, 'Uso por bloques horarios dentro del edificio de laboratorios.');

-- 17. Préstamos de ejemplo (1 activo, 1 vencido, 1 devuelto)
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
    'Entrega verificada en jornada de la tarde'
),
(
    'PR-20261202-0002',
    3,
    5,
    2,
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY),
    NULL,
    0,
    NULL,
    'Prototipo de monitoreo ambiental para proyecto de asignatura',
    'VENCIDO',
    'Préstamo respaldado por docente para estudiante de otra carrera'
),
(
    'PR-20261128-0003',
    2,
    NULL,
    3,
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
    3, 5, 14, 2, 3,
    1, 'LEVE',
    'Retraso menor de 15 minutos en traslado del rack tras evento.',
    'NINGUNA', 'NINGUNA',
    0.00, 'RESUELTA', DATE_SUB(NOW(), INTERVAL 8 DAY), DATE_SUB(NOW(), INTERVAL 8 DAY),
    'Aclarado con la solicitante, sin daños al equipo.'
);

-- 21. Bitácora de seguimiento de incidencias
INSERT INTO seguimiento_incidencias (id_incidencia, id_custodio, estado_anterior, estado_nuevo, comentario, monto_registrado, fecha_evento) VALUES
(1, 1, NULL, 'ABIERTA', 'Switch TP-Link 16P retirado de rack y trasladado al taller de mantenimiento.', 850.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
(2, 3, NULL, 'ABIERTA', 'Notificado retraso de 15 minutos al finalizar defensa estudiantil.', 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
(2, 3, 'ABIERTA', 'RESUELTA', 'Rack devuelto completo en Área de Innovación sin novedades.', 0.00, DATE_SUB(NOW(), INTERVAL 8 DAY));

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

-- 23. Registro adicional en historial de estado (el alta inicial de los 14 recursos ya se registró vía trigger)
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
    'Comisión de Auditoría UNAH',
    'Comisión Bienes Nacionales - Tegucigalpa',
    NULL,
    14,
    1,
    'Levantamiento semestral de inventario; un switch reportado en taller de mantenimiento.'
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
