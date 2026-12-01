-- =====================================================================
-- PROYECTO: CineMax - Sistema Web de Gestión de Cine
-- SCRIPT: DDL (Data Definition Language)
-- MOTOR: MySQL 8.x
-- =====================================================================

DROP DATABASE IF EXISTS cinemax_db;
CREATE DATABASE cinemax_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE cinemax_db;

-- 1. ROL ---------------------------------------------------------------
CREATE TABLE rol (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(30) NOT NULL UNIQUE
);

-- 2. USUARIO -----------------------------------------------------------
CREATE TABLE usuario (
  id       INT AUTO_INCREMENT PRIMARY KEY,
  nombre   VARCHAR(100) NOT NULL,
  email    VARCHAR(120) NOT NULL UNIQUE,
  password VARCHAR(100) NOT NULL,          -- hash BCrypt
  activo   BOOLEAN      NOT NULL DEFAULT TRUE,
  rol_id   INT          NOT NULL,
  CONSTRAINT fk_usuario_rol FOREIGN KEY (rol_id) REFERENCES rol(id)
);

-- 3. PELICULA ----------------------------------------------------------
CREATE TABLE pelicula (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  titulo        VARCHAR(150) NOT NULL,
  genero        VARCHAR(50),
  duracion_min  INT          NOT NULL CHECK (duracion_min > 0),
  clasificacion VARCHAR(10),
  poster_url    VARCHAR(255)
);

-- 4. SALA --------------------------------------------------------------
CREATE TABLE sala (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  nombre    VARCHAR(50) NOT NULL UNIQUE,
  capacidad INT         NOT NULL CHECK (capacidad > 0)
);

-- 5. SILLA -------------------------------------------------------------
CREATE TABLE silla (
  id      INT AUTO_INCREMENT PRIMARY KEY,
  fila    CHAR(1) NOT NULL,
  numero  INT     NOT NULL,
  sala_id INT     NOT NULL,
  CONSTRAINT fk_silla_sala FOREIGN KEY (sala_id) REFERENCES sala(id),
  CONSTRAINT uq_silla UNIQUE (sala_id, fila, numero)
);

-- 6. FUNCION -----------------------------------------------------------
CREATE TABLE funcion (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  pelicula_id INT           NOT NULL,
  sala_id     INT           NOT NULL,
  fecha_hora  DATETIME      NOT NULL,
  precio      DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
  CONSTRAINT fk_funcion_pelicula FOREIGN KEY (pelicula_id) REFERENCES pelicula(id),
  CONSTRAINT fk_funcion_sala     FOREIGN KEY (sala_id)     REFERENCES sala(id),
  CONSTRAINT uq_funcion UNIQUE (sala_id, fecha_hora)
);

-- 7. BOLETA ------------------------------------------------------------
CREATE TABLE boleta (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  codigo       VARCHAR(20) NOT NULL UNIQUE,
  funcion_id   INT         NOT NULL,
  silla_id     INT         NOT NULL,
  usuario_id   INT         NULL,             -- cliente que compra en línea
  vendedor_id  INT         NULL,             -- taquillero que vende
  estado       ENUM('PAGADA','USADA') NOT NULL DEFAULT 'PAGADA',
  fecha_compra DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_boleta_funcion  FOREIGN KEY (funcion_id)  REFERENCES funcion(id),
  CONSTRAINT fk_boleta_silla    FOREIGN KEY (silla_id)    REFERENCES silla(id),
  CONSTRAINT fk_boleta_usuario  FOREIGN KEY (usuario_id)  REFERENCES usuario(id),
  CONSTRAINT fk_boleta_vendedor FOREIGN KEY (vendedor_id) REFERENCES usuario(id),
  CONSTRAINT uq_boleta_silla UNIQUE (funcion_id, silla_id)
);

-- 8. PRODUCTO ----------------------------------------------------------
CREATE TABLE producto (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80)   NOT NULL UNIQUE,
  precio DECIMAL(10,2) NOT NULL CHECK (precio >= 0),
  stock  INT           NOT NULL CHECK (stock >= 0)
);

-- 9. VENTA_CONFITERIA --------------------------------------------------
CREATE TABLE venta_confiteria (
  id        INT AUTO_INCREMENT PRIMARY KEY,
  cajero_id INT           NOT NULL,
  fecha     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  total     DECIMAL(10,2) NOT NULL DEFAULT 0,
  CONSTRAINT fk_venta_cajero FOREIGN KEY (cajero_id) REFERENCES usuario(id)
);

-- 10. DETALLE_VENTA ----------------------------------------------------
CREATE TABLE detalle_venta (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  venta_id    INT           NOT NULL,
  producto_id INT           NOT NULL,
  cantidad    INT           NOT NULL CHECK (cantidad > 0),
  subtotal    DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_detalle_venta    FOREIGN KEY (venta_id)    REFERENCES venta_confiteria(id) ON DELETE CASCADE,
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES producto(id)
);

-- Índices para la cartelera y los reportes
CREATE INDEX idx_funcion_fecha ON funcion(fecha_hora);
CREATE INDEX idx_boleta_fecha  ON boleta(fecha_compra);
