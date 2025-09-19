drop table if exists Productos;
drop table if exists ApiTokens;

-- Tabla Productos (CRUD)
CREATE TABLE Productos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(255) NOT NULL,
    descripcion TEXT,
    precio DOUBLE,
    cantidad INT,
    fechaCreacion DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ApiTokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(500),
    isActive BOOLEAN DEFAULT TRUE,
    createdAt DATETIME DEFAULT CURRENT_TIMESTAMP,
    lastUsedAt DATETIME,
    INDEX idx_token_active (token, isActive)
);

-- Insertar un token de ejemplo
INSERT INTO ApiTokens (token, description) VALUES ('MI_TOKEN_DESDE_BD_123', 'Token de desarrollo desde BD');
INSERT INTO ApiTokens (token, description) VALUES ('TOKEN_PARA_FRONTEND_APP', 'Token para aplicación frontend');

-- Insert de productos
INSERT INTO Productos (nombre, descripcion, precio, cantidad, fechaCreacion) VALUES
('Laptop', 'Laptop profesional', 18500.00, 10, NOW()),
('Mouse', 'Mouse inalámbrico', 350.00, 50, NOW()),
('Teclado', 'Teclado mecánico', 1200.00, 30, NOW()),
('Monitor', 'Monitor 24 pulgadas', 3200.00, 15, NOW()),
('Impresora', 'Impresora multifuncional', 2500.00, 8, NOW()),
('Tablet', 'Tablet Android', 4200.00, 12, NOW()),
('Smartphone', 'Teléfono inteligente', 7800.00, 20, NOW()),
('Auriculares', 'Auriculares Bluetooth', 650.00, 40, NOW()),
('Cámara', 'Cámara digital', 5400.00, 7, NOW()),
('Disco Duro', 'Disco duro externo 1TB', 1100.00, 25, NOW()),
('Memoria USB', 'Memoria USB 64GB', 180.00, 60, NOW()),
('Router', 'Router WiFi', 900.00, 18, NOW()),
('Proyector', 'Proyector portátil', 3500.00, 5, NOW()),
('Silla Gamer', 'Silla ergonómica', 2900.00, 6, NOW()),
('Microfono', 'Micrófono profesional', 800.00, 14, NOW()),
('Webcam', 'Webcam HD', 450.00, 22, NOW()),
('Fuente Poder', 'Fuente de poder 600W', 950.00, 11, NOW()),
('Tarjeta Video', 'Tarjeta gráfica 8GB', 7200.00, 4, NOW()),
('SSD', 'Disco SSD 512GB', 1300.00, 16, NOW()),
('Altavoces', 'Altavoces estéreo', 650.00, 13, NOW());
