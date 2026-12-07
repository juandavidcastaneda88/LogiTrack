-- LogiTrack S.A. - Esquema relacional para MySQL 8.x
-- Ejecutar con un usuario que tenga permisos para crear bases de datos/tablas.
CREATE DATABASE IF NOT EXISTS logitrack_db
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE logitrack_db;

CREATE TABLE IF NOT EXISTS usuarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(80) NOT NULL,
  apellido VARCHAR(80) NOT NULL,
  direccion VARCHAR(180) NOT NULL,
  correo VARCHAR(140) NOT NULL,
  password VARCHAR(255) NOT NULL,
  rol VARCHAR(20) NOT NULL,
  estado VARCHAR(20) NOT NULL,
  fecha_registro DATETIME NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_usuarios_correo (correo)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS bodegas (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  ubicacion VARCHAR(180) NOT NULL,
  capacidad DECIMAL(14,2) NOT NULL,
  encargado VARCHAR(120) NOT NULL,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS productos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  nombre VARCHAR(140) NOT NULL,
  categoria VARCHAR(100) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  precio DECIMAL(14,2) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_productos_stock (stock)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS inventarios (
  id BIGINT NOT NULL AUTO_INCREMENT,
  bodega_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_inventario_bodega_producto (bodega_id, producto_id),
  CONSTRAINT fk_inventario_bodega FOREIGN KEY (bodega_id) REFERENCES bodegas(id),
  CONSTRAINT fk_inventario_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimientos (
  id BIGINT NOT NULL AUTO_INCREMENT,
  fecha DATETIME NOT NULL,
  tipo VARCHAR(24) NOT NULL,
  usuario_id BIGINT NOT NULL,
  bodega_origen_id BIGINT NULL,
  bodega_destino_id BIGINT NULL,
  PRIMARY KEY (id),
  KEY idx_movimientos_fecha (fecha),
  CONSTRAINT fk_movimiento_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
  CONSTRAINT fk_movimiento_origen FOREIGN KEY (bodega_origen_id) REFERENCES bodegas(id),
  CONSTRAINT fk_movimiento_destino FOREIGN KEY (bodega_destino_id) REFERENCES bodegas(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS movimiento_detalles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  movimiento_id BIGINT NOT NULL,
  producto_id BIGINT NOT NULL,
  cantidad INT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_detalle_movimiento FOREIGN KEY (movimiento_id) REFERENCES movimientos(id),
  CONSTRAINT fk_detalle_producto FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS auditorias (
  id BIGINT NOT NULL AUTO_INCREMENT,
  tipo_operacion VARCHAR(16) NOT NULL,
  fecha_hora DATETIME NOT NULL,
  usuario_id BIGINT NULL,
  usuario_correo VARCHAR(140) NULL,
  entidad VARCHAR(80) NOT NULL,
  entidad_id BIGINT NULL,
  valores_anteriores TEXT NULL,
  valores_nuevos TEXT NULL,
  PRIMARY KEY (id),
  KEY idx_auditoria_fecha (fecha_hora),
  KEY idx_auditoria_usuario_operacion (usuario_id, tipo_operacion),
  CONSTRAINT fk_auditoria_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
) ENGINE=InnoDB;
