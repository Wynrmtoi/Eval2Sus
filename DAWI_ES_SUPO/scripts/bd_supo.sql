-- ============================================================
-- Script de creación de base de datos BD_SUPO (Pregunta 01)
-- Proyecto DAWI_ES_SUPO - CyberTurismo
-- Ejecutar con un usuario administrador de MySQL, por ejemplo:
--   mysql -u root -p < bd_supo.sql
-- ============================================================

-- Usuario que usa la aplicacion (ver application.properties:
-- spring.datasource.username=dbuser / spring.datasource.password=dbpass)
CREATE USER IF NOT EXISTS 'dbuser'@'localhost' IDENTIFIED BY 'dbpass';
CREATE USER IF NOT EXISTS 'dbuser'@'127.0.0.1' IDENTIFIED BY 'dbpass';

-- Crear la base de datos
DROP DATABASE IF EXISTS bd_supo;
CREATE DATABASE bd_supo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_supo;

-- Tabla: destino
CREATE TABLE destino (
    id_destino INT AUTO_INCREMENT PRIMARY KEY,
    nom_destino VARCHAR(100) NOT NULL,
    pre_destino DECIMAL(10,2) NOT NULL
);

-- Insertar 3 registros de prueba en destino
INSERT INTO destino (nom_destino, pre_destino) VALUES
('Machu Picchu', 450.00),
('Cusco', 350.00),
('Lago Titicaca', 280.00);

-- Tabla: reserva
CREATE TABLE reserva (
    num_reserva INT AUTO_INCREMENT PRIMARY KEY,
    fch_reserva DATE NOT NULL,
    nom_cliente VARCHAR(100) NOT NULL,
    id_destino INT NOT NULL,
    cantidad INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    FOREIGN KEY (id_destino) REFERENCES destino(id_destino)
);

-- Insertar 3 registros de prueba en reserva con estado
INSERT INTO reserva (fch_reserva, nom_cliente, id_destino, cantidad, estado) VALUES
('2024-01-15', 'Juan Pérez', 1, 2, 'CONFIRMADO'),
('2024-02-20', 'María García', 2, 3, 'PENDIENTE'),
('2024-03-10', 'Carlos López', 3, 1, 'CANCELADO');

-- Permisos del usuario de la aplicacion sobre bd_supo
GRANT ALL PRIVILEGES ON bd_supo.* TO 'dbuser'@'localhost';
GRANT ALL PRIVILEGES ON bd_supo.* TO 'dbuser'@'127.0.0.1';
FLUSH PRIVILEGES;

-- Verificar los datos insertados
SELECT * FROM destino;
SELECT * FROM reserva;

-- Verificacion del reporte de la Pregunta 03 (JOIN reserva-destino):
-- numero, fecha, cliente, destino (tipo de atencion), precio, cantidad, monto y estado
SELECT r.num_reserva, r.fch_reserva, r.nom_cliente,
       d.nom_destino AS destino, d.pre_destino AS precio,
       r.cantidad, (d.pre_destino * r.cantidad) AS monto_total, r.estado
FROM reserva r
INNER JOIN destino d ON r.id_destino = d.id_destino
ORDER BY r.num_reserva;