-- =====================================================
-- Tienda Web de Videojuegos - Script de base de datos
-- Ejecutar completo en MySQL Workbench (Ctrl+Shift+Enter)
-- =====================================================
CREATE DATABASE IF NOT EXISTS tienda_web CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda_web;

-- Se borran en orden inverso por las llaves foráneas
DROP TABLE IF EXISTS detalle_pedido;
DROP TABLE IF EXISTS pedidos;
DROP TABLE IF EXISTS videojuegos;
DROP TABLE IF EXISTS clientes;
DROP TABLE IF EXISTS categorias;

CREATE TABLE categorias (
    id     INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE videojuegos (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nombre       VARCHAR(100) NOT NULL,
    descripcion  VARCHAR(500) NOT NULL DEFAULT '',
    precio       DECIMAL(10,2) NOT NULL CHECK (precio > 0),
    stock        INT NOT NULL DEFAULT 0 CHECK (stock >= 0),
    imagen       VARCHAR(100) NULL,
    id_categoria INT NOT NULL,
    CONSTRAINT fk_videojuego_categoria FOREIGN KEY (id_categoria) REFERENCES categorias(id)
);

-- Las contraseñas NO se guardan en texto: solo hash PBKDF2 + sal.
-- Los usuarios de prueba (admin y cliente) los crea la aplicación al arrancar.
CREATE TABLE clientes (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    nombre          VARCHAR(80) NOT NULL,
    correo          VARCHAR(120) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(100) NOT NULL,
    salt            VARCHAR(50) NOT NULL,
    rol             VARCHAR(10) NOT NULL DEFAULT 'CLIENTE' CHECK (rol IN ('ADMIN', 'CLIENTE')),
    fecha_registro  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE pedidos (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    id_cliente INT NOT NULL,
    fecha      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    total      DECIMAL(12,2) NOT NULL,
    estado     VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADO',
    CONSTRAINT fk_pedido_cliente FOREIGN KEY (id_cliente) REFERENCES clientes(id)
);

CREATE TABLE detalle_pedido (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    id_pedido       INT NOT NULL,
    id_videojuego   INT NOT NULL,
    cantidad        INT NOT NULL CHECK (cantidad > 0),
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_detalle_pedido FOREIGN KEY (id_pedido) REFERENCES pedidos(id),
    CONSTRAINT fk_detalle_videojuego FOREIGN KEY (id_videojuego) REFERENCES videojuegos(id)
);

-- Datos de ejemplo (los mismos del avance de la semana 12)
INSERT INTO categorias (nombre) VALUES ('Acción'), ('Deportes'), ('Aventura'), ('Simulación');

INSERT INTO videojuegos (nombre, descripcion, precio, stock, id_categoria) VALUES
('Apex Legends', 'Battle royale por equipos con héroes únicos.', 25000, 10, 1),
('FIFA 27', 'Simulador de fútbol con equipos y ligas reales.', 48000, 5, 2),
('Minecraft', 'Construye y explora mundos infinitos.', 9000, 20, 3),
('Stardew Valley', 'Administra tu granja y vive en el campo.', 8500, 15, 4);

-- Comprobación rápida
SELECT v.id, v.nombre, v.precio, v.stock, c.nombre AS categoria
FROM videojuegos v JOIN categorias c ON c.id = v.id_categoria;
