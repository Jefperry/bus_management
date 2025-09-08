-- Initial schema creation for PTFMS

CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('USER', 'DRIVER', 'MANAGER') NOT NULL,
    full_name VARCHAR(120),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE routes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(16) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    service_hours JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE vehicles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plate_number VARCHAR(20) NOT NULL UNIQUE,
    model VARCHAR(80) NOT NULL,
    capacity INT NOT NULL,
    status ENUM(
        'ACTIVE',
        'IN_MAINTENANCE',
        'INACTIVE'
    ) NOT NULL DEFAULT 'ACTIVE',
    route_id BIGINT NULL,
    primary_driver_id BIGINT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NULL ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_vehicle_route FOREIGN KEY (route_id) REFERENCES routes (id),
    CONSTRAINT fk_vehicle_driver FOREIGN KEY (primary_driver_id) REFERENCES users (id)
);

CREATE TABLE break_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    driver_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    start_time DATETIME NOT NULL,
    end_time DATETIME NULL,
    reason TEXT,
    location_lat DECIMAL(9, 6),
    location_lng DECIMAL(9, 6),
    status ENUM('OPEN', 'CLOSED', 'FLAGGED') DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_breaklog_driver FOREIGN KEY (driver_id) REFERENCES users (id),
    CONSTRAINT fk_breaklog_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicles (id)
);

CREATE TABLE refresh_tokens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE audit_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    actor_user_id BIGINT,
    action VARCHAR(64) NOT NULL,
    entity_type VARCHAR(64),
    entity_id BIGINT,
    meta_json JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create indexes for better performance
CREATE INDEX idx_break_logs_driver_id ON break_logs (driver_id);

CREATE INDEX idx_break_logs_vehicle_id ON break_logs (vehicle_id);

CREATE INDEX idx_break_logs_start_time ON break_logs (start_time);

CREATE INDEX idx_audit_logs_actor_user_id ON audit_logs (actor_user_id);

CREATE INDEX idx_audit_logs_entity_type ON audit_logs (entity_type);

CREATE INDEX idx_audit_logs_created_at ON audit_logs (created_at);