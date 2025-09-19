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