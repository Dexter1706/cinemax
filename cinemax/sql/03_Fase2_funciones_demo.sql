-- =====================================================================
-- PROYECTO: CineMax - Fase 2
-- SCRIPT: funciones de demostración para hoy, mañana y pasado mañana
-- Úselo si la base de datos ya existe (creada en la Fase 1): las funciones
-- del DML original quedaron en fechas pasadas y la cartelera saldría vacía.
-- Se puede ejecutar cualquier día; INSERT IGNORE omite las repetidas
-- gracias a la restricción UNIQUE(sala_id, fecha_hora).
-- =====================================================================
USE cinemax_db;

INSERT IGNORE INTO funcion (pelicula_id, sala_id, fecha_hora, precio) VALUES
(1, 1, TIMESTAMP(CURDATE(), '15:00:00'), 14000),
(1, 1, TIMESTAMP(CURDATE(), '19:00:00'), 16000),
(2, 2, TIMESTAMP(CURDATE(), '16:00:00'), 12000),
(3, 2, TIMESTAMP(CURDATE(), '21:00:00'), 16000),
(4, 3, TIMESTAMP(CURDATE(), '14:00:00'), 22000),
(5, 3, TIMESTAMP(CURDATE(), '20:30:00'), 25000),
(2, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '15:30:00'), 12000),
(5, 1, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '20:00:00'), 16000),
(3, 2, TIMESTAMP(CURDATE() + INTERVAL 1 DAY, '22:00:00'), 16000),
(4, 3, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '14:00:00'), 22000),
(1, 2, TIMESTAMP(CURDATE() + INTERVAL 2 DAY, '19:30:00'), 16000);
