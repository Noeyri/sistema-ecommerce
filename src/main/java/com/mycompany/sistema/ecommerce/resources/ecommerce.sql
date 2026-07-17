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
    nombre          VARCHAR(100) NOT NULL,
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

-- Migracion para bases ya existentes (creadas antes de agregar el
-- seguimiento de estado del pedido). Si la tabla "pedidos" ya existia sin
-- esta columna, esto la agrega sin tocar los datos; si la tabla se acaba
-- de crear con el CREATE TABLE de arriba, este bloque no hace nada.
ALTER TABLE pedidos ADD COLUMN IF NOT EXISTS estado VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE';
ALTER TABLE pedidos DROP CONSTRAINT IF EXISTS pedidos_estado_check;
ALTER TABLE pedidos ADD CONSTRAINT pedidos_estado_check CHECK (estado IN ('PENDIENTE', 'PROCESANDO', 'ENTREGADO'));

-- Índices para las columnas usadas en JOIN / búsquedas frecuentes
CREATE INDEX IF NOT EXISTS idx_pedidos_usuario
    ON pedidos (id_usuario);

CREATE INDEX IF NOT EXISTS idx_detalle_pedido
    ON detalle_pedido (id_pedido);

CREATE INDEX IF NOT EXISTS idx_detalle_producto
    ON detalle_pedido (id_producto);

-- Insertando un usuario administrador de prueba
INSERT INTO usuarios (
    nombre,
    email,
    telefono,
    password,
    rol,
    fecha_registro
)
VALUES (
    'Admin Demo',
    'admin@demo.com',
    '999666333',
    '$2a$10$djat0ZEkjbgaki47L4Thoewowl7eD1TjnYWEw3kjNswGrY9O3JgH2', --admin123
    'Admin',
    CURRENT_DATE
);

-- Insertando un usuario cliente de prueba
INSERT INTO usuarios (
    nombre,
    email,
    telefono,
    password,
    rol,
    fecha_registro
)
VALUES (
    'Juan Pérez',
    'juan@demo.com',
    '987654321',
    '$2a$12$sW2GHjQouvDdRU3x35h/uexX4y35aUt.z3tq08IYAbO/ts/lUXK6G', --cliente123
    'Cliente',
    CURRENT_DATE
);

SELECT * FROM usuarios;
SELECT * FROM pedidos;
SELECT * FROM detalle_pedido;

UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =1;
UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =2;
UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =3;
UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =4;
UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =5;
UPDATE pedidos SET estado = 'ENTREGADO' WHERE id_pedido =6;