-- Reemplaza la categoría 'Espacios de Laboratorio' por 'Mobiliario y Equipo de Oficina'
-- y actualiza el recurso de ejemplo UNAH-CH-ESP-001 sin perder datos existentes.
USE lab_unah_choluteca;

UPDATE categorias_recurso
SET nombre = 'Mobiliario y Equipo de Oficina',
    descripcion = 'Mesas técnicas, sillas ergonómicas, atriles, pizarras móviles y equipo de oficina del laboratorio.'
WHERE nombre = 'Espacios de Laboratorio';

UPDATE politicas_prestamo
SET horas_maximas_estandar = 8,
    permite_excepcion_multidia = 1,
    requiere_verificacion_accesorios = 0,
    observaciones = 'Verificar integridad estructural, patas, ruedas y superficies del mobiliario y equipo de oficina.'
WHERE id_categoria = (
    SELECT id_categoria FROM categorias_recurso WHERE nombre = 'Mobiliario y Equipo de Oficina' LIMIT 1
);

DELETE FROM recurso_imagenes
WHERE id_recurso IN (
    SELECT id_recurso FROM recursos WHERE numero_inventario = 'UNAH-CH-ESP-001'
);

UPDATE recursos
SET numero_inventario = 'UNAH-CH-MOB-001',
    nombre = 'Mesa de Trabajo Técnica con Regleta',
    modelo = 'Mesa Modular Lab 1.60m',
    descripcion = 'Mesa metálica reforzada con superficie antiestática y canaleta para prácticas y oficina',
    cantidad_disponible = IF(cantidad_disponible = cantidad_total, 4, cantidad_disponible),
    cantidad_total = 4,
    fecha_adquisicion = '2024-04-10',
    vida_util_meses = 96,
    observaciones_fisicas = 'Superficie y patas niveladoras en buen estado'
WHERE numero_inventario = 'UNAH-CH-ESP-001';
