-- ==========================================================
-- Gestor de Inventario - Esquema de la base de datos
-- Segunda entrega: familia, ubicacion, item (+ herramienta, opcional)
-- ==========================================================

SET NAMES utf8mb4;

CREATE TABLE familia (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL UNIQUE,
  descripcion VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ubicacion (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(80) NOT NULL UNIQUE,
  descripcion VARCHAR(255)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE item (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(120) NOT NULL,
  descripcion VARCHAR(255),
  tipo ENUM('CONSUMIBLE','HERRAMIENTA') NOT NULL,
  familia_id INT NOT NULL,
  ubicacion_id INT NULL,
  stock INT NULL CHECK (stock >= 0),
  stock_minimo INT NOT NULL DEFAULT 0 CHECK (stock_minimo >= 0),
  FOREIGN KEY (familia_id) REFERENCES familia(id),
  FOREIGN KEY (ubicacion_id) REFERENCES ubicacion(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Opcional en la segunda entrega
CREATE TABLE herramienta (
  id INT AUTO_INCREMENT PRIMARY KEY,
  item_id INT NOT NULL,
  codigo VARCHAR(50) NOT NULL UNIQUE,
  estado ENUM('DISPONIBLE','ASIGNADA','AVERIADA','BAJA') NOT NULL DEFAULT 'DISPONIBLE',
  ubicacion_id INT NULL,
  FOREIGN KEY (item_id) REFERENCES item(id),
  FOREIGN KEY (ubicacion_id) REFERENCES ubicacion(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
