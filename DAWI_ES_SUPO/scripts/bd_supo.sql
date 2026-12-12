CREATE USER IF NOT EXISTS 'dbuser'@'localhost' IDENTIFIED BY 'dbpass';
CREATE USER IF NOT EXISTS 'dbuser'@'127.0.0.1' IDENTIFIED BY 'dbpass';

DROP DATABASE IF EXISTS bd_supo;
CREATE DATABASE bd_supo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE bd_supo;

CREATE TABLE destino (
    id_destino INT AUTO_INCREMENT PRIMARY KEY,
    nom_destino VARCHAR(100) NOT NULL,
    pre_destino DECIMAL(10,2) NOT NULL
);

INSERT INTO destino (nom_destino, pre_destino) VALUES
('Machu Picchu', 450.00),
('Cusco', 350.00),
('Lago Titicaca', 280.00);

CREATE TABLE reserva (
    num_reserva INT AUTO_INCREMENT PRIMARY KEY,
    fch_reserva DATE NOT NULL,
    nom_cliente VARCHAR(100) NOT NULL,
    id_destino INT NOT NULL,
    cantidad INT NOT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    FOREIGN KEY (id_destino) REFERENCES destino(id_destino)
);

INSERT INTO reserva (fch_reserva, nom_cliente, id_destino, cantidad, estado) VALUES
('2024-01-15', 'Juan Pérez', 1, 2, 'CONFIRMADO'),
('2024-02-20', 'María García', 2, 3, 'PENDIENTE'),
('2024-03-10', 'Carlos López', 3, 1, 'CANCELADO');

GRANT ALL PRIVILEGES ON bd_supo.* TO 'dbuser'@'localhost';
GRANT ALL PRIVILEGES ON bd_supo.* TO 'dbuser'@'127.0.0.1';
FLUSH PRIVILEGES;

SELECT * FROM destino;
SELECT * FROM reserva;

SELECT r.num_reserva, r.fch_reserva, r.nom_cliente,
       d.nom_destino AS destino, d.pre_destino AS precio,
       r.cantidad, (d.pre_destino * r.cantidad) AS monto_total, r.estado
FROM reserva r
INNER JOIN destino d ON r.id_destino = d.id_destino
ORDER BY r.num_reserva;
