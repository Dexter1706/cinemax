-- =====================================================================
-- PROYECTO: CineMax - Fase 3
-- SCRIPT: combos y productos adicionales de confitería
-- Úselo si la base de datos ya existe (creada en las Fases 1 y 2).
-- INSERT IGNORE omite los que ya existan (producto.nombre es UNIQUE).
-- "Chocolatina" queda con stock 3 para demostrar EARS-18 (sin stock suficiente).
-- =====================================================================
USE cinemax_db;

INSERT IGNORE INTO producto (nombre, precio, stock) VALUES
('Combo clásico',  19000, 60),   -- crispetas medianas + gaseosa
('Combo familiar', 45000, 30),   -- 2 crispetas grandes + 4 gaseosas
('Combo niños',    15000, 40),   -- crispetas pequeñas + jugo + sorpresa
('Chocolatina',     5000,  3);
