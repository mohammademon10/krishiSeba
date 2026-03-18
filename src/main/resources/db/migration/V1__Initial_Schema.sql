-- V1__Complete_Initial_Schema.sql

CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(60) NOT NULL,
    full_name VARCHAR(100),
    phone_number VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    account_non_locked BOOLEAN NOT NULL DEFAULT TRUE,
    credentials_non_expired BOOLEAN NOT NULL DEFAULT TRUE,
    address VARCHAR(500),
    city VARCHAR(100),
    district VARCHAR(100),
    postal_code VARCHAR(20),
    last_login_at TIMESTAMP,
    login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_username ON users(username);
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_role ON users(role);

CREATE TABLE IF NOT EXISTS equipment (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    name VARCHAR(150) NOT NULL,
    description TEXT,
    price_per_day DECIMAL(12,2) NOT NULL,
    brand VARCHAR(100),
    model VARCHAR(100),
    manufacture_year INTEGER,
    condition VARCHAR(50),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING_APPROVAL',
    retailer_id BIGINT NOT NULL,
    admin_id BIGINT,
    total_quantity INTEGER NOT NULL DEFAULT 1,
    available BOOLEAN NOT NULL DEFAULT FALSE,
    requires_operator BOOLEAN NOT NULL DEFAULT FALSE,
    operator_price_per_day DECIMAL(12,2),
    delivery_available BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_base_price DECIMAL(12,2),
    delivery_price_per_km DECIMAL(12,2),
    cancellation_policy TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_equipment_retailer FOREIGN KEY (retailer_id) REFERENCES users(id),
    CONSTRAINT fk_equipment_admin FOREIGN KEY (admin_id) REFERENCES users(id)
);

CREATE INDEX idx_equip_retailer ON equipment(retailer_id);
CREATE INDEX idx_equip_status ON equipment(status);
CREATE INDEX idx_equip_type ON equipment(type);

CREATE TABLE IF NOT EXISTS rentals (
    id BIGSERIAL PRIMARY KEY,
    farmer_id BIGINT NOT NULL,
    equipment_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    quantity INTEGER NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    total_cost DECIMAL(12,2) NOT NULL,
    deposit_amount DECIMAL(12,2),
    paid_amount DECIMAL(12,2) DEFAULT 0.00,
    payment_status VARCHAR(20) DEFAULT 'PENDING',
    payment_method VARCHAR(100),
    payment_reference VARCHAR(100),
    payment_date TIMESTAMP,
    delivery_address VARCHAR(500),
    delivery_city VARCHAR(100),
    delivery_district VARCHAR(100),
    contact_number VARCHAR(20),
    requires_delivery BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_cost DECIMAL(8,2) DEFAULT 0.00,
    requires_operator BOOLEAN NOT NULL DEFAULT FALSE,
    operator_cost DECIMAL(8,2) DEFAULT 0.00,
    delivered_at TIMESTAMP,
    returned_at TIMESTAMP,
    notes VARCHAR(1000),
    cancellation_reason VARCHAR(1000),
    cancelled_at TIMESTAMP,
    cancelled_by BIGINT,
    return_notes VARCHAR(1000),
    damage_report VARCHAR(1000),
    damage_cost DECIMAL(10,2) DEFAULT 0.00,
    deposit_refunded BOOLEAN NOT NULL DEFAULT FALSE,
    refunded_amount DECIMAL(10,2) DEFAULT 0.00,
    refunded_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rental_farmer FOREIGN KEY (farmer_id) REFERENCES users(id),
    CONSTRAINT fk_rental_equipment FOREIGN KEY (equipment_id) REFERENCES equipment(id),
    CONSTRAINT fk_rental_cancelled_by FOREIGN KEY (cancelled_by) REFERENCES users(id)
);

CREATE INDEX idx_rental_farmer ON rentals(farmer_id);
CREATE INDEX idx_rental_equipment ON rentals(equipment_id);
CREATE INDEX idx_rental_status ON rentals(status);
CREATE INDEX idx_rental_dates ON rentals(start_date, end_date);
CREATE INDEX idx_rental_created ON rentals(created_at);
