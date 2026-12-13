-- Datos de demostración opcionales. Ejecutar después de schema.sql.
-- Los registros existentes no se sobrescriben al repetir el script.

USE logitrack_db;

INSERT INTO bodegas (id, nombre, ubicacion, capacidad, encargado) VALUES
(1, 'Bodega Bogotá', 'Bogotá D.C.', 1200.00, 'Laura Gómez'),
(2, 'Bodega Medellín', 'Medellín, Antioquia', 900.00, 'Carlos Ruiz'),
(3, 'Bodega Cali', 'Cali, Valle del Cauca', 750.00, 'María Torres')
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO productos (id, nombre, categoria, stock, precio) VALUES
(1, 'Portátil empresarial', 'Tecnología', 18, 4200000.00),
(2, 'Monitor 24 pulgadas', 'Tecnología', 7, 680000.00),
(3, 'Teclado inalámbrico', 'Accesorios', 35, 95000.00),
(4, 'Mouse óptico', 'Accesorios', 52, 48000.00),
(5, 'Silla ergonómica', 'Mobiliario', 12, 780000.00),
(6, 'Disco SSD 1 TB', 'Almacenamiento', 9, 310000.00)
ON DUPLICATE KEY UPDATE id = id;

INSERT INTO inventarios (bodega_id, producto_id, cantidad) VALUES
(1, 1, 8), (2, 1, 6), (3, 1, 4),
(1, 2, 3), (2, 2, 2), (3, 2, 2),
(1, 3, 15), (2, 3, 12), (3, 3, 8),
(1, 4, 20), (2, 4, 18), (3, 4, 14),
(1, 5, 5), (2, 5, 4), (3, 5, 3),
(1, 6, 4), (2, 6, 3), (3, 6, 2)
ON DUPLICATE KEY UPDATE id = id;

-- La cuenta ADMIN se inicializa desde Spring Boot.
-- La contraseña se configura mediante ADMIN_PASSWORD y se almacena con BCrypt.