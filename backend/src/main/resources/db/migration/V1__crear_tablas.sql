-- ==========================================================
-- V1 - Esquema inicial: familia, ubicacion, item
-- Migración de Flyway: NO modificar una vez aplicada.
-- Para cambiar el esquema, crear V2__descripcion.sql
-- ==========================================================

SET NAMES utf8mb4;

CREATE TABLE familia (
  id          INT          AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(80)  NOT NULL UNIQUE,
  descripcion VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ubicacion (
  id          INT          AUTO_INCREMENT PRIMARY KEY,
  nombre      VARCHAR(80)  NOT NULL UNIQUE,
  descripcion VARCHAR(255) NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE item (
  id           INT          AUTO_INCREMENT PRIMARY KEY,
  nombre       VARCHAR(120) NOT NULL,
  descripcion  VARCHAR(255) NULL,
  tipo         ENUM('CONSUMIBLE','HERRAMIENTA') NOT NULL,
  familia_id   INT          NOT NULL,
  ubicacion_id INT          NULL,
  -- Los consumibles tienen stock (cantidad); las herramientas no (se calcula por unidades)
  stock        INT          NULL CHECK (stock >= 0),
  stock_minimo INT          NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
  -- Un CONSUMIBLE debe tener stock; una HERRAMIENTA no puede tenerlo
  CONSTRAINT chk_stock_tipo CHECK (
    (tipo = 'CONSUMIBLE' AND stock IS NOT NULL) OR
    (tipo = 'HERRAMIENTA' AND stock IS NULL)
  ),
  FOREIGN KEY (familia_id)   REFERENCES familia(id)   ON DELETE RESTRICT,
  FOREIGN KEY (ubicacion_id) REFERENCES ubicacion(id) ON DELETE RESTRICT,
  INDEX idx_item_nombre     (nombre),
  INDEX idx_item_familia_id (familia_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
