CREATE DATABASE ecommerce;

CREATE TABLE IF NOT EXISTS usuarios (
    id_usuario      SERIAL PRIMARY KEY,
    nombre          VARCHAR(100) NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    telefono        VARCHAR(15),
    password        VARCHAR(255) NOT NULL,
    rol             VARCHAR(20) NOT NULL DEFAULT 'Cliente'
                    CHECK (rol IN ('Cliente', 'Admin')),
    fecha_registro  DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE IF NOT EXISTS productos (
    id_producto     SERIAL PRIMARY KEY,
    codigo          VARCHAR(20) NOT NULL UNIQUE,
    nombre          VARCHAR(100) NOT NULL,
    categoria       VARCHAR(50),
    marca           VARCHAR(50),
    modelo          VARCHAR(50),
    precio          NUMERIC(10,2) NOT NULL CHECK (precio >= 0),
    stock           INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0)
);

CREATE TABLE IF NOT EXISTS pedidos (
    id_pedido       SERIAL PRIMARY KEY,
    id_usuario      INTEGER NOT NULL,
    fecha_pedido    DATE NOT NULL DEFAULT CURRENT_DATE,
    total           NUMERIC(10,2) NOT NULL DEFAULT 0 CHECK (total >= 0),
    estado          VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE'
                    CHECK (estado IN ('PENDIENTE', 'PROCESANDO', 'ENTREGADO')),
    CONSTRAINT fk_pedido_usuario
        FOREIGN KEY (id_usuario)
        REFERENCES usuarios (id_usuario)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS detalle_pedido (
    id_detalle      SERIAL PRIMARY KEY,
    id_pedido       INTEGER NOT NULL,
    id_producto     INTEGER NOT NULL,
    cantidad        INTEGER NOT NULL CHECK (cantidad > 0),
    subtotal        NUMERIC(10,2) NOT NULL CHECK (subtotal >= 0),
    CONSTRAINT fk_detalle_pedido
        FOREIGN KEY (id_pedido)
        REFERENCES pedidos (id_pedido)
        ON DELETE CASCADE,
    CONSTRAINT fk_detalle_producto
        FOREIGN KEY (id_producto)
        REFERENCES productos (id_producto)
        ON DELETE RESTRICT
);

-- Indices para las columnas usadas en JOIN / busquedas frecuentes
CREATE INDEX IF NOT EXISTS idx_pedidos_usuario ON pedidos (id_usuario);
CREATE INDEX IF NOT EXISTS idx_detalle_pedido ON detalle_pedido (id_pedido);
CREATE INDEX IF NOT EXISTS idx_detalle_producto ON detalle_pedido (id_producto);
CREATE INDEX IF NOT EXISTS idx_productos_codigo ON productos (codigo);

-- =========================================================
-- Usuarios
-- =========================================================

-- Administrador
INSERT INTO usuarios (nombre, email, telefono, password, rol, fecha_registro) VALUES
('Admin Demo', 'admin@demo.com', '999666333', '$2a$10$djat0ZEkjbgaki47L4Thoewowl7eD1TjnYWEw3kjNswGrY9O3JgH2', 'Admin', CURRENT_DATE); -- admin123

-- Cliente original + 10 clientes nuevos (misma password de prueba: cliente123)
INSERT INTO usuarios (nombre, email, telefono, password, rol, fecha_registro) VALUES
('Juan Pérez',       'juan@demo.com',      '987654321', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('María Gonzáles',   'maria@demo.com',     '987111222', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Carlos Ramírez',   'carlos@demo.com',    '987222333', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Lucía Fernández',  'lucia@demo.com',     '987333444', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Jorge Torres',     'jorge@demo.com',     '987444555', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Ana Quispe',       'ana@demo.com',       '987555666', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Pedro Salazar',    'pedro@demo.com',     '987666777', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Rosa Mendoza',     'rosa@demo.com',      '987777888', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Miguel Castro',    'miguel@demo.com',    '987888999', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Valeria Rojas',    'valeria@demo.com',   '987999000', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE),
('Diego Vargas',     'diego@demo.com',     '987000111', '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', 'Cliente', CURRENT_DATE);
-- id_usuario resultante: 1=Admin, 2=Juan, 3=María, 4=Carlos, 5=Lucía, 6=Jorge, 7=Ana, 8=Pedro, 9=Rosa, 10=Miguel, 11=Valeria, 12=Diego

-- =========================================================
-- Productos (12 productos de catalogo)
-- =========================================================

INSERT INTO productos (codigo, nombre, categoria, marca, modelo, stock, precio) VALUES
('TEC009', 'Laptop HP Pavilion 14',        'Laptops',        'HP',       'Pavilion 14-dv2', 5,  3199.00),
('TEC010', 'Monitor LG 27" IPS',           'Monitores',      'LG',       '27MP60G',         10, 899.00),
('TEC011', 'Webcam Logitech C920',         'Accesorios',     'Logitech', 'C920 HD Pro',     18, 249.00),
('TEC012', 'Silla Gamer Cougar',           'Muebles',        'Cougar',   'Armor One',       4,  799.00),
('TEC013', 'Router TP-Link AX1500',        'Redes',          'TP-Link',  'Archer AX21',     14, 249.90),
('TEC014', 'Disco Duro Externo 1TB',       'Almacenamiento', 'Seagate',  'Expansion 1TB',   20, 189.00),
('TEC015', 'Parlante Bluetooth JBL Go 3',  'Audio',          'JBL',      'Go 3',            0,  99.00),
('TEC016', 'Laptop Acer Aspire 5',         'Laptops',        'Acer',     'Aspire 5 A515',   7,  2699.00),
('TEC017', 'Monitor AOC 22" Full HD',      'Monitores',      'AOC',      '22B2H',           9,  549.00),
('TEC018', 'Microfono USB Fifine',         'Audio',          'Fifine',   'K669B',           0,  129.00),
('TEC019', 'Estabilizador de Voltaje Forza','Accesorios',    'Forza',    'FVE-1210',        22, 89.90),
('TEC020', 'Mochila Porta Laptop 15.6"',   'Accesorios',     'Targus',   'CityLite Pro',    16, 139.00);
-- id_producto resultante: 1=TEC009 ... 12=TEC020, en el mismo orden de arriba

-- =========================================================
-- Pedidos (20) + detalle_pedido
-- Cada total en "pedidos" cuadra exactamente con la suma de
-- sus lineas en "detalle_pedido" (precio * cantidad).
-- =========================================================

INSERT INTO pedidos (id_usuario, fecha_pedido, total, estado) VALUES
(2,  '2026-01-05', 3199.00, 'ENTREGADO'),   -- 1
(2,  '2026-01-18',  378.00, 'PENDIENTE'),   -- 2
(3,  '2026-02-03',  899.00, 'ENTREGADO'),   -- 3
(3,  '2026-02-20',  297.00, 'PROCESANDO'),  -- 4
(4,  '2026-03-02', 2699.00, 'ENTREGADO'),   -- 5
(4,  '2026-03-15',  498.00, 'PENDIENTE'),   -- 6
(5,  '2026-03-28',  549.00, 'ENTREGADO'),   -- 7
(5,  '2026-04-04',  258.00, 'PROCESANDO'),  -- 8
(6,  '2026-04-19',  799.00, 'ENTREGADO'),   -- 9
(6,  '2026-05-01',  269.70, 'PENDIENTE'),   -- 10
(7,  '2026-05-14', 3388.00, 'ENTREGADO'),   -- 11
(7,  '2026-05-27',  278.00, 'PROCESANDO'),  -- 12
(8,  '2026-06-02',  899.00, 'ENTREGADO'),   -- 13
(8,  '2026-06-15',  499.80, 'PENDIENTE'),   -- 14
(9,  '2026-06-28',  798.00, 'ENTREGADO'),   -- 15
(9,  '2026-07-03',  189.00, 'PROCESANDO'),  -- 16
(10, '2026-07-08', 2699.00, 'ENTREGADO'),   -- 17
(10, '2026-07-11',  198.00, 'PENDIENTE'),   -- 18
(11, '2026-07-15',  928.00, 'ENTREGADO'),   -- 19
(12, '2026-07-18', 3199.00, 'PROCESANDO');  -- 20

INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, subtotal) VALUES
(1,  1,  1, 3199.00),
(2,  6,  2,  378.00),
(3,  2,  1,  899.00),
(4,  7,  3,  297.00),
(5,  8,  1, 2699.00),
(6,  3,  2,  498.00),
(7,  9,  1,  549.00),
(8,  10, 2,  258.00),
(9,  4,  1,  799.00),
(10, 11, 3,  269.70),
(11, 1,  1, 3199.00),
(11, 6,  1,  189.00),
(12, 12, 2,  278.00),
(13, 2,  1,  899.00),
(14, 5,  2,  499.80),
(15, 9,  1,  549.00),
(15, 3,  1,  249.00),
(16, 6,  1,  189.00),
(17, 8,  1, 2699.00),
(18, 7,  2,  198.00),
(19, 4,  1,  799.00),
(19, 10, 1,  129.00),
(20, 1,  1, 3199.00);

SELECT * FROM usuarios;
SELECT * FROM productos;
SELECT * FROM pedidos;
SELECT * FROM detalle_pedido;