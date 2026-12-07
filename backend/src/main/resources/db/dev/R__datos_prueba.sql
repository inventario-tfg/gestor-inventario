-- ==========================================================
-- Gestor de Inventario - Datos de prueba
-- Empresa de reformas e instalaciones
-- ==========================================================

SET NAMES utf8mb4;

-- ----------------------------------------------------------
-- Script REPETIBLE de Flyway (solo perfil dev).
-- Se vuelve a ejecutar cada vez que cambia su contenido:
-- borra los datos de prueba y los vuelve a cargar.
-- Al añadir tablas que dependan de estas (herramienta, movimiento...),
-- borrarlas aquí ANTES que item.
-- ----------------------------------------------------------
DELETE FROM item;
DELETE FROM familia;
DELETE FROM ubicacion;

-- Reiniciar los contadores para que los ids vuelvan a empezar en 1
-- (los INSERT de abajo usan familia_id y ubicacion_id fijos)
ALTER TABLE item      AUTO_INCREMENT = 1;
ALTER TABLE familia   AUTO_INCREMENT = 1;
ALTER TABLE ubicacion AUTO_INCREMENT = 1;

-- ----------------------------------------------------------
-- Familias (5)
-- ----------------------------------------------------------
INSERT INTO familia (nombre, descripcion) VALUES
  ('Fijaciones',              'Tornillos, tacos, anclajes y elementos de sujeción'),
  ('Electricidad',            'Cable, cinta aislante, conectores y herramientas eléctricas'),
  ('Fontanería',              'Tubería, teflón, racores y herramientas de fontanería'),
  ('Herramientas eléctricas', 'Taladros, amoladoras, sierras y similares'),
  ('Herramientas manuales',   'Llaves, destornilladores, niveles y útiles de mano');

-- ----------------------------------------------------------
-- Ubicaciones (4)
-- Las ubicaciones se cargan por script en esta entrega
-- ----------------------------------------------------------
INSERT INTO ubicacion (nombre, descripcion) VALUES
  ('Almacén A - Estante 1', 'Fijaciones y materiales pequeños'),
  ('Almacén A - Estante 3', 'Material eléctrico y cables'),
  ('Almacén B',             'Herramientas y equipos grandes'),
  ('Furgoneta 1',           'Material de uso frecuente en obra');

-- ----------------------------------------------------------
-- Ítems (12)
--   - 8 consumibles (stock NOT NULL)
--   - 4 herramientas (stock NULL)
--   - 2 consumibles por debajo de stock_minimo (stock < stock_minimo)
--   - 1 ítem sin ubicacion_id
--   - Familia "Electricidad" tiene consumibles y herramienta
-- ----------------------------------------------------------

-- Fijaciones (3 consumibles)
INSERT INTO item (nombre, descripcion, tipo, familia_id, ubicacion_id, stock, stock_minimo) VALUES
  ('Tornillos M6',
   'Tornillo métrico M6 x 40 mm, cabeza hexagonal. Caja de 100 unidades.',
   'CONSUMIBLE', 1, 1, 50, 20),

  ('Tacos de nailon 8 mm',
   'Taco de expansión de nailon para pared. Bolsa de 50 unidades.',
   'CONSUMIBLE', 1, 1, 8, 25),   -- stock 8 < minimo 25 → stock bajo

  ('Anclajes metálicos M10',
   'Anclaje de expansión metálico M10. Caja de 25 unidades.',
   'CONSUMIBLE', 1, 1, 30, 10);

-- Electricidad (2 consumibles + 1 herramienta)
INSERT INTO item (nombre, descripcion, tipo, familia_id, ubicacion_id, stock, stock_minimo) VALUES
  ('Cable eléctrico 2,5 mm²',
   'Cable unipolar H07V-K flexible 2,5 mm², color negro. Metros disponibles.',
   'CONSUMIBLE', 2, 2, 5, 20),   -- stock 5 < minimo 20 → stock bajo

  ('Cinta aislante negra',
   'Cinta aislante PVC 19 mm x 20 m. Temperatura máx. 70 °C.',
   'CONSUMIBLE', 2, 4, 12, 5),

  ('Polímetro digital',
   'Multímetro digital compacto con medición de CA/CC, resistencia y continuidad.',
   'HERRAMIENTA', 2, 3, NULL, 0);

-- Fontanería (2 consumibles)
INSERT INTO item (nombre, descripcion, tipo, familia_id, ubicacion_id, stock, stock_minimo) VALUES
  ('Teflón 12 mm',
   'Cinta de PTFE (teflón) 12 mm x 15 m para sellado de roscas.',
   'CONSUMIBLE', 3, 4, 20, 5),

  ('Racor recto 1/2"',
   'Racor de latón recto macho-macho 1/2". Caja de 10 unidades.',
   'CONSUMIBLE', 3, NULL, 15, 5);  -- sin ubicacion: pendiente de asignar

-- Herramientas eléctricas (2 herramientas)
INSERT INTO item (nombre, descripcion, tipo, familia_id, ubicacion_id, stock, stock_minimo) VALUES
  ('Taladro percutor',
   'Taladro percutor inalámbrico 18V. Las unidades se gestionan individualmente.',
   'HERRAMIENTA', 4, 3, NULL, 0),

  ('Nivel láser autonivelante',
   'Nivel láser de líneas cruzadas, alcance 15 m, trípode incluido.',
   'HERRAMIENTA', 4, 3, NULL, 0);

-- Herramientas manuales (2 herramientas)
INSERT INTO item (nombre, descripcion, tipo, familia_id, ubicacion_id, stock, stock_minimo) VALUES
  ('Juego de llaves combinadas',
   'Juego de 12 llaves combinadas de 8 a 19 mm, acabado cromado.',
   'HERRAMIENTA', 5, 3, NULL, 0),

  ('Nivel de burbuja 60 cm',
   'Nivel de aluminio de 60 cm con tres burbujas y protecciones de goma.',
   'HERRAMIENTA', 5, 3, NULL, 0);
