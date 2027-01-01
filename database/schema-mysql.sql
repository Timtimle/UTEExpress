-- UTEExpress: cấu trúc CSDL cho MySQL 8+
-- Không bắt buộc chạy: ứng dụng tự tạo bảng (spring.jpa.hibernate.ddl-auto=update).
-- Dùng khi cần nộp script, vẽ sơ đồ hoặc tạo CSDL thủ công.

CREATE DATABASE IF NOT EXISTS uteexpress CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE uteexpress;

CREATE TABLE provinces (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(10) NOT NULL,
    name VARCHAR(100) NOT NULL,
    region VARCHAR(20) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_provinces PRIMARY KEY (id),
    CONSTRAINT uk_provinces_code UNIQUE (code)
);

CREATE TABLE branches (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NULL,
    province_id BIGINT NOT NULL,
    is_hub BIT(1) NOT NULL,
    is_active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_branches PRIMARY KEY (id),
    CONSTRAINT uk_branches_code UNIQUE (code),
    CONSTRAINT fk_branches_province_id FOREIGN KEY (province_id) REFERENCES provinces (id)
);

CREATE TABLE app_users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password VARCHAR(100) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NULL,
    address VARCHAR(255) NULL,
    province_id BIGINT NULL,
    avatar VARCHAR(255) NULL,
    role VARCHAR(20) NOT NULL,
    branch_id BIGINT NULL,
    enabled BIT(1) NOT NULL,
    locked BIT(1) NOT NULL,
    token_version INT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_app_users PRIMARY KEY (id),
    CONSTRAINT uk_app_users_username UNIQUE (username),
    CONSTRAINT uk_app_users_email UNIQUE (email),
    CONSTRAINT fk_app_users_province_id FOREIGN KEY (province_id) REFERENCES provinces (id),
    CONSTRAINT fk_app_users_branch_id FOREIGN KEY (branch_id) REFERENCES branches (id)
);

CREATE TABLE service_packages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(255) NULL,
    multiplier DECIMAL(5, 2) NOT NULL,
    inner_days INT NOT NULL,
    intra_days INT NOT NULL,
    inter_days INT NOT NULL,
    sort_order INT NOT NULL,
    is_active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_service_packages PRIMARY KEY (id),
    CONSTRAINT uk_service_packages_code UNIQUE (code)
);

CREATE TABLE pricing_rules (
    id BIGINT NOT NULL AUTO_INCREMENT,
    zone VARCHAR(20) NOT NULL,
    base_fee BIGINT NOT NULL,
    base_weight INT NOT NULL,
    extra_fee BIGINT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_pricing_rules PRIMARY KEY (id),
    CONSTRAINT uk_pricing_rules_zone UNIQUE (zone)
);

CREATE TABLE vouchers (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(30) NOT NULL,
    description VARCHAR(255) NULL,
    discount_type VARCHAR(20) NOT NULL,
    discount_value BIGINT NOT NULL,
    max_discount BIGINT NOT NULL,
    min_fee BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    quantity INT NOT NULL,
    used_count INT NOT NULL,
    is_active BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_vouchers PRIMARY KEY (id),
    CONSTRAINT uk_vouchers_code UNIQUE (code)
);

CREATE TABLE shipments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tracking_code VARCHAR(20) NOT NULL,
    version BIGINT NOT NULL,
    sender_id BIGINT NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    sender_phone VARCHAR(20) NOT NULL,
    sender_address VARCHAR(255) NOT NULL,
    sender_province_id BIGINT NOT NULL,
    receiver_name VARCHAR(100) NOT NULL,
    receiver_phone VARCHAR(20) NOT NULL,
    receiver_address VARCHAR(255) NOT NULL,
    receiver_province_id BIGINT NOT NULL,
    goods_name VARCHAR(150) NOT NULL,
    goods_type VARCHAR(20) NOT NULL,
    weight INT NOT NULL,
    length_cm INT NOT NULL,
    width_cm INT NOT NULL,
    height_cm INT NOT NULL,
    declared_value BIGINT NOT NULL,
    note VARCHAR(500) NULL,
    service_package_id BIGINT NOT NULL,
    shipping_fee BIGINT NOT NULL,
    insurance_fee BIGINT NOT NULL,
    cod_fee BIGINT NOT NULL,
    discount BIGINT NOT NULL,
    total_fee BIGINT NOT NULL,
    voucher_id BIGINT NULL,
    fee_payer VARCHAR(20) NOT NULL,
    fee_paid BIT(1) NOT NULL,
    cod_amount BIGINT NOT NULL,
    cod_status VARCHAR(20) NOT NULL,
    cod_paid_at DATETIME(6) NULL,
    status VARCHAR(30) NOT NULL,
    origin_branch_id BIGINT NOT NULL,
    destination_branch_id BIGINT NOT NULL,
    current_branch_id BIGINT NULL,
    pickup_shipper_id BIGINT NULL,
    delivery_shipper_id BIGINT NULL,
    delivery_attempts INT NOT NULL,
    fail_reason VARCHAR(255) NULL,
    proof_image VARCHAR(255) NULL,
    expected_delivery_date DATE NULL,
    delivered_at DATETIME(6) NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_shipments PRIMARY KEY (id),
    CONSTRAINT uk_shipments_tracking_code UNIQUE (tracking_code),
    CONSTRAINT fk_shipments_sender_id FOREIGN KEY (sender_id) REFERENCES app_users (id),
    CONSTRAINT fk_shipments_sender_province_id FOREIGN KEY (sender_province_id) REFERENCES provinces (id),
    CONSTRAINT fk_shipments_receiver_province_id FOREIGN KEY (receiver_province_id) REFERENCES provinces (id),
    CONSTRAINT fk_shipments_service_package_id FOREIGN KEY (service_package_id) REFERENCES service_packages (id),
    CONSTRAINT fk_shipments_voucher_id FOREIGN KEY (voucher_id) REFERENCES vouchers (id),
    CONSTRAINT fk_shipments_origin_branch_id FOREIGN KEY (origin_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_shipments_destination_branch_id FOREIGN KEY (destination_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_shipments_current_branch_id FOREIGN KEY (current_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_shipments_pickup_shipper_id FOREIGN KEY (pickup_shipper_id) REFERENCES app_users (id),
    CONSTRAINT fk_shipments_delivery_shipper_id FOREIGN KEY (delivery_shipper_id) REFERENCES app_users (id)
);

CREATE TABLE tracking_events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shipment_id BIGINT NOT NULL,
    status VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    location VARCHAR(150) NULL,
    actor_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_tracking_events PRIMARY KEY (id),
    CONSTRAINT fk_tracking_events_shipment_id FOREIGN KEY (shipment_id) REFERENCES shipments (id),
    CONSTRAINT fk_tracking_events_actor_id FOREIGN KEY (actor_id) REFERENCES app_users (id)
);

CREATE TABLE trips (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL,
    from_branch_id BIGINT NOT NULL,
    to_branch_id BIGINT NOT NULL,
    vehicle_plate VARCHAR(20) NOT NULL,
    driver_name VARCHAR(100) NOT NULL,
    driver_phone VARCHAR(20) NULL,
    status VARCHAR(20) NOT NULL,
    departed_at DATETIME(6) NOT NULL,
    arrived_at DATETIME(6) NULL,
    created_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_trips PRIMARY KEY (id),
    CONSTRAINT uk_trips_code UNIQUE (code),
    CONSTRAINT fk_trips_from_branch_id FOREIGN KEY (from_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_trips_to_branch_id FOREIGN KEY (to_branch_id) REFERENCES branches (id),
    CONSTRAINT fk_trips_created_by FOREIGN KEY (created_by) REFERENCES app_users (id)
);

CREATE TABLE cash_collections (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shipment_id BIGINT NOT NULL,
    shipper_id BIGINT NOT NULL,
    branch_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    submitted_at DATETIME(6) NULL,
    received_by BIGINT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_cash_collections PRIMARY KEY (id),
    CONSTRAINT fk_cash_collections_shipment_id FOREIGN KEY (shipment_id) REFERENCES shipments (id),
    CONSTRAINT fk_cash_collections_shipper_id FOREIGN KEY (shipper_id) REFERENCES app_users (id),
    CONSTRAINT fk_cash_collections_branch_id FOREIGN KEY (branch_id) REFERENCES branches (id),
    CONSTRAINT fk_cash_collections_received_by FOREIGN KEY (received_by) REFERENCES app_users (id)
);

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    content VARCHAR(500) NOT NULL,
    link VARCHAR(255) NULL,
    seen BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_notifications PRIMARY KEY (id),
    CONSTRAINT fk_notifications_user_id FOREIGN KEY (user_id) REFERENCES app_users (id)
);

CREATE TABLE chat_messages (
    id BIGINT NOT NULL AUTO_INCREMENT,
    shipment_id BIGINT NOT NULL,
    author_id BIGINT NOT NULL,
    content VARCHAR(1000) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_chat_messages PRIMARY KEY (id),
    CONSTRAINT fk_chat_messages_shipment_id FOREIGN KEY (shipment_id) REFERENCES shipments (id),
    CONSTRAINT fk_chat_messages_author_id FOREIGN KEY (author_id) REFERENCES app_users (id)
);

CREATE TABLE otp_tokens (
    id BIGINT NOT NULL AUTO_INCREMENT,
    email VARCHAR(120) NOT NULL,
    type VARCHAR(20) NOT NULL,
    code_hash VARCHAR(100) NOT NULL,
    expires_at DATETIME(6) NOT NULL,
    attempts INT NOT NULL,
    used BIT(1) NOT NULL,
    created_at DATETIME(6) NOT NULL,
    CONSTRAINT pk_otp_tokens PRIMARY KEY (id)
);

CREATE TABLE trip_shipments (
    trip_id BIGINT NOT NULL,
    shipment_id BIGINT NOT NULL,
    CONSTRAINT fk_trip_shipments_trip FOREIGN KEY (trip_id) REFERENCES trips (id),
    CONSTRAINT fk_trip_shipments_shipment FOREIGN KEY (shipment_id) REFERENCES shipments (id)
);

CREATE INDEX idx_user_role_branch ON app_users (role, branch_id);
CREATE INDEX idx_shipment_status ON shipments (status);
CREATE INDEX idx_shipment_sender ON shipments (sender_id);
CREATE INDEX idx_shipment_created ON shipments (created_at);
CREATE INDEX idx_event_shipment ON tracking_events (shipment_id);
CREATE INDEX idx_cash_shipper ON cash_collections (shipper_id, status);
CREATE INDEX idx_notification_user ON notifications (user_id, seen);
CREATE INDEX idx_chat_shipment ON chat_messages (shipment_id);
CREATE INDEX idx_otp_email ON otp_tokens (email, type);
