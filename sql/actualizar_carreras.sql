-- Actualización rápida de nombres oficiales de carreras (UNAH Campus Choluteca)
-- Útil si ya tiene la base lab_unah_choluteca instalada y no desea reiniciar sus datos actuales.
USE lab_unah_choluteca;

UPDATE carreras
SET nombre = 'Ingeniería en Sistemas Computacionales'
WHERE codigo_carrera = 'ISC';

UPDATE carreras
SET codigo_carrera = 'IAG',
    nombre = 'Ingeniería Agroindustrial'
WHERE codigo_carrera IN ('IND', 'IAG');
