
CREATE TABLE categorias (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    categoria_id BIGINT NOT NULL,
    nombre VARCHAR(255) NOT NULL,
    marca VARCHAR(255) NOT NULL,
    presentacion VARCHAR(255) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    existencia INT NOT NULL,
    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
) ENGINE=InnoDB;

CREATE TABLE pedidos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    fecha DATETIME(6) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    total_estimado DECIMAL(14,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE detalles_pedido (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    producto_id BIGINT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12,2) NOT NULL,
    subtotal DECIMAL(14,2) NOT NULL,
    FOREIGN KEY (pedido_id) REFERENCES pedidos(id),
    FOREIGN KEY (producto_id) REFERENCES productos(id)
) ENGINE=InnoDB;

START TRANSACTION;
INSERT INTO categorias (id, nombre) VALUES
    (1, 'Abarrotes'), (2, 'Limpieza'), (3, 'Bebidas'), (4, 'Cafetería');

INSERT INTO productos (id, categoria_id, nombre, marca, presentacion, precio, existencia) VALUES
    (1, 1, 'Arroz blanco', 'Campo Claro', 'Bolsa de 1 kg', 34.90, 30),
    (2, 2, 'Detergente líquido', 'Brisa', 'Botella de 3 L', 100.00, 20),
    (3, 3, 'Agua natural', 'Fuente Azul', '2 botellas de 600 ml', 24.00, 24),
    (4, 4, 'Café en grano', 'Sierra', 'Bolsa de 500 g', 119.00, 16);
COMMIT;
