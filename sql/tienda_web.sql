-- =====================================================
-- Tienda Web de Videojuegos - Script de base de datos
-- Ejecutar completo en MySQL Workbench (Ctrl+Shift+Enter)
-- =====================================================
CREATE DATABASE IF NOT EXISTS tienda_web CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tienda_web;

-- Se borran en orden inverso por las llaves foráneas
DROP TABLE IF EXISTS recomendaciones;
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
    plataforma   VARCHAR(30) NOT NULL,
    valoracion   DECIMAL(2,1) NOT NULL DEFAULT 0 CHECK (valoracion BETWEEN 0 AND 5),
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

-- Conexiones manuales del grafo de recomendaciones (par de videojuegos parecidos)
CREATE TABLE recomendaciones (
    id_videojuego_a INT NOT NULL,
    id_videojuego_b INT NOT NULL,
    PRIMARY KEY (id_videojuego_a, id_videojuego_b),
    CONSTRAINT fk_rec_a FOREIGN KEY (id_videojuego_a) REFERENCES videojuegos(id) ON DELETE CASCADE,
    CONSTRAINT fk_rec_b FOREIGN KEY (id_videojuego_b) REFERENCES videojuegos(id) ON DELETE CASCADE
);


-- Categorías (agrupadas)
INSERT INTO categorias (nombre) VALUES
('Acción y Aventura'),
('Plataformas'),
('Simulación y Party'),
('Terror y Supervivencia'),
('Lucha'),
('Carreras y Deportes'),
('RPG y Estrategia');

-- Videojuegos (la descripción se completa luego con el CSV)
INSERT INTO videojuegos (nombre, descripcion, precio, stock, id_categoria, plataforma, valoracion) VALUES
('Resident Evil 4 Remake', 'Leon S. Kennedy viaja a un remoto pueblo europeo para rescatar a la hija del presidente en esta reimaginacion moderna de terror y accion.', 9481, 2, (SELECT id FROM categorias WHERE nombre = 'Terror y Supervivencia'), 'PS5', 4.9),
('Astro Bot', 'Aventura de plataformas en 3D donde exploras decenas de galaxias para rescatar a la tripulacion perdida de la nave nodriza de PlayStation.', 7485, 3, (SELECT id FROM categorias WHERE nombre = 'Plataformas'), 'PS5', 4.8),
('Ratchet & Clank: Rift Apart', 'Accion interdimensional en la que saltas instantaneamente entre mundos paralelos para detener a un emperador robotico.', 28950, 9, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'PS5', 4.6),
('Ghost of Yotei', 'Aventura de accion en mundo abierto ambientada en las tierras salvajes alrededor del monte Yotei en el Japon feudal de 1603.', 38000, 4, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'PS5', 4.7),
('Super Mario Bros. Wonder', 'Juego clasico de plataformas en 2D donde las Flores Maravilla transforman los niveles y las reglas del escenario de forma sorprendente.', 24900, 2, (SELECT id FROM categorias WHERE nombre = 'Plataformas'), 'Nintendo Switch', 4.9),
('Animal Crossing: New Horizons', 'Simulador relajante en el que disenas tu propia isla desierta, decoras tu hogar y convives con vecinos animales en tiempo real.', 29600, 4, (SELECT id FROM categorias WHERE nombre = 'Simulación y Party'), 'Nintendo Switch', 4.7),
('Mario Party Superstars', 'Coleccion de tableros clasicos de Nintendo 64 y 100 minijuegos de toda la saga para competir en modo local o en linea.', 31950, 7, (SELECT id FROM categorias WHERE nombre = 'Simulación y Party'), 'Nintendo Switch', 4.5),
('Mortal Kombat 1', 'Reinicio del universo de lucha con un sistema de combate renovado, luchadores kameo de apoyo y su caracteristico nivel de violencia.', 21950, 6, (SELECT id FROM categorias WHERE nombre = 'Lucha'), 'Nintendo Switch', 4.2),
('Forza Horizon 6', 'Festival automovilistico de mundo abierto con cientos de autos licenciados, clima dinamico y carreras tanto en asfalto como fuera de pista.', 18400, 3, (SELECT id FROM categorias WHERE nombre = 'Carreras y Deportes'), 'Xbox Series X/S', 4.8),
('Fable', 'Juego de rol y fantasia cargado de humor britanico donde tus decisiones morales moldean tu reputacion y el destino del reino de Albion.', 23000, 8, (SELECT id FROM categorias WHERE nombre = 'RPG y Estrategia'), 'Xbox Series X/S', 4.4),
('Grand Theft Auto VI', 'Entrega de accion en mundo abierto ambientada en el estado de Leonida y las calles de Vice City siguiendo a una pareja de criminales.', 16100, 1, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'Xbox Series X/S', 4.9),
('Project Zomboid', 'Simulador isometrico de supervivencia realista donde debes buscar recursos, construir refugios y resistir lo maximo posible en un apocalipsis zombi.', 7485, 10, (SELECT id FROM categorias WHERE nombre = 'Terror y Supervivencia'), 'PC', 4.7),
('Helldivers 2', 'Shooter cooperativo en tercera persona donde escuadrones de soldados luchan por la Supertierra contra hordas alienigenas en planetas hostiles.', 20400, 5, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'PC', 4.6),
('Warhammer 40,000: Dawn of War IV', 'Estrategia en tiempo real de ciencia ficcion oscura con batallas tacticas a gran escala entre facciones iconicas del milenio 41.', 30500, 12, (SELECT id FROM categorias WHERE nombre = 'RPG y Estrategia'), 'PC', 4.3),
('Apex Legends', 'Battle royale por equipos donde eliges entre leyendas con habilidades unicas y compites hasta ser el ultimo escuadron en pie.', 25000, 10, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'PC', 4.5),
('FC 27', 'Simulador de futbol con equipos, ligas y jugadores reales para competir en partidos rapidos, torneos o en linea.', 48000, 5, (SELECT id FROM categorias WHERE nombre = 'Carreras y Deportes'), 'PS5', 4.3),
('Minecraft', 'Juego de construccion y exploracion en mundos infinitos donde recolectas recursos, fabricas herramientas y sobrevives a la noche.', 9000, 20, (SELECT id FROM categorias WHERE nombre = 'Acción y Aventura'), 'Nintendo Switch', 4.8),
('Stardew Valley', 'Simulador de granja donde cultivas, cuidas animales, pescas y haces amistad con los habitantes de un pueblo tranquilo.', 8500, 15, (SELECT id FROM categorias WHERE nombre = 'Simulación y Party'), 'Nintendo Switch', 4.9);

-- Conexiones manuales del grafo de recomendaciones (además de las de misma categoría)
INSERT INTO recomendaciones (id_videojuego_a, id_videojuego_b)
SELECT a.id, b.id FROM videojuegos a JOIN videojuegos b ON 
  ((a.nombre, b.nombre) IN (('Ghost of Yotei', 'Forza Horizon 6'), ('Grand Theft Auto VI', 'Forza Horizon 6'), ('Helldivers 2', 'Warhammer 40,000: Dawn of War IV'), ('Fable', 'Ghost of Yotei'), ('Minecraft', 'Project Zomboid'), ('Mortal Kombat 1', 'Resident Evil 4 Remake'), ('Mortal Kombat 1', 'Apex Legends'), ('Astro Bot', 'Ratchet & Clank: Rift Apart'), ('Stardew Valley', 'Minecraft'), ('FC 27', 'Mario Party Superstars'), ('Super Mario Bros. Wonder', 'Mario Party Superstars'), ('Fable', 'Stardew Valley')));

-- Comprobación rápida
SELECT v.id, v.nombre, v.plataforma, v.valoracion, v.precio, v.stock, c.nombre AS categoria
FROM videojuegos v JOIN categorias c ON c.id = v.id_categoria ORDER BY c.nombre, v.nombre;
