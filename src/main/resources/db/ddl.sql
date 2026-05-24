-- =====================================================
-- DDL SQL para PostgreSQL - Sistema de Inventario


-- Eliminar tablas si existen (en orden inverso por dependencias)
DROP TABLE IF EXISTS gastos CASCADE;
DROP TABLE IF EXISTS user_revoked_permissions CASCADE;
DROP TABLE IF EXISTS user_additional_permissions CASCADE;
DROP TABLE IF EXISTS user_roles CASCADE;
DROP TABLE IF EXISTS role_permissions CASCADE;
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS role CASCADE;
DROP TABLE IF EXISTS permission CASCADE;

-- =====================================================
-- TABLAS BASE (sin dependencias)
-- =====================================================

-- Tabla: permission
CREATE TABLE permission (
    code VARCHAR(255) PRIMARY KEY
);

-- Tabla: role
CREATE TABLE role (
    name VARCHAR(255) PRIMARY KEY
);

-- Tabla: role_permissions (relación Role <-> Permission)
CREATE TABLE role_permissions (
    role_name VARCHAR(255) NOT NULL,
    permission_code VARCHAR(255) NOT NULL,
    PRIMARY KEY (role_name, permission_code),
    CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_name) 
        REFERENCES role(name) ON DELETE CASCADE,
    CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_code) 
        REFERENCES permission(code) ON DELETE CASCADE
);

-- =====================================================
-- TABLA: users
-- =====================================================

CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    first_name VARCHAR(255),
    last_name VARCHAR(255),
    username VARCHAR(255),
    email VARCHAR(255),
    password VARCHAR(255),
    enabled BOOLEAN DEFAULT FALSE,
    locked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    created_by BIGINT,
    updated_by BIGINT,
    owner_id BIGINT,
    CONSTRAINT fk_users_owner FOREIGN KEY (owner_id) 
        REFERENCES users(id) ON DELETE SET NULL
);

-- Índices para users
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_owner_id ON users(owner_id);

-- =====================================================
-- TABLAS DE RELACIÓN: users <-> roles/permissions
-- =====================================================

-- Tabla: user_roles
CREATE TABLE user_roles (
    user_id BIGINT NOT NULL,
    role_name VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, role_name),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_roles_role FOREIGN KEY (role_name) 
        REFERENCES role(name) ON DELETE CASCADE
);

-- Tabla: user_additional_permissions
CREATE TABLE user_additional_permissions (
    user_id BIGINT NOT NULL,
    permission_code VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, permission_code),
    CONSTRAINT fk_user_add_perms_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_add_perms_permission FOREIGN KEY (permission_code) 
        REFERENCES permission(code) ON DELETE CASCADE
);

-- Tabla: user_revoked_permissions
CREATE TABLE user_revoked_permissions (
    user_id BIGINT NOT NULL,
    permission_code VARCHAR(255) NOT NULL,
    PRIMARY KEY (user_id, permission_code),
    CONSTRAINT fk_user_rev_perms_user FOREIGN KEY (user_id) 
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_rev_perms_permission FOREIGN KEY (permission_code) 
        REFERENCES permission(code) ON DELETE CASCADE
);

-- Tabla: gastos (1:N con users)
CREATE TABLE gastos (
    id SERIAL PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    mes_anio DATE NOT NULL, -- El primer día del mes al que pertenece el gasto
    hipoteca DECIMAL(12,2) DEFAULT 0,
    alquiler DECIMAL(12,2) DEFAULT 0,
    luz DECIMAL(12,2) DEFAULT 0,
    agua DECIMAL(12,2) DEFAULT 0,
    wifi DECIMAL(12,2) DEFAULT 0,
    gas DECIMAL(12,2) DEFAULT 0,
    gasolina DECIMAL(12,2) DEFAULT 0,
    transporte_publico DECIMAL(12,2) DEFAULT 0,
    restaurante DECIMAL(12,2) DEFAULT 0,
    comida DECIMAL(12,2) DEFAULT 0,
    gimnasio DECIMAL(12,2) DEFAULT 0,
    telefono DECIMAL(12,2) DEFAULT 0,
    seguro_salud DECIMAL(12,2) DEFAULT 0,
    seguro_hogar DECIMAL(12,2) DEFAULT 0,
    seguro_coche DECIMAL(12,2) DEFAULT 0,
    otros_prestamos DECIMAL(12,2) DEFAULT 0,
    otros_gastos DECIMAL(12,2) DEFAULT 0,
	inversiones DECIMAL(12,2) DEFAULT 0,
    comentario TEXT
);

-- =====================================================
-- COMENTARIOS EN LAS TABLAS
-- =====================================================

COMMENT ON TABLE users IS 'Tabla de usuarios del sistema';
COMMENT ON TABLE role IS 'Roles de usuario';
COMMENT ON TABLE permission IS 'Permisos del sistema';
