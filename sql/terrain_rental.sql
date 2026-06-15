-- Full manual setup script
-- Usage: mysql -u root -p < sql/terrain_rental.sql

CREATE DATABASE IF NOT EXISTS terrain_rental;
USE terrain_rental;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS terrains (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id BIGINT NOT NULL,
    title VARCHAR(255) NOT NULL,
    description TEXT NULL,
    location VARCHAR(255) NOT NULL,
    area_size DECIMAL(10, 2) NOT NULL,
    price_per_day DECIMAL(10, 2) NOT NULL,
    available_from DATETIME NULL,
    available_to DATETIME NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    main_image_id BIGINT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_terrains_owner
        FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS terrain_images (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    terrain_id BIGINT NOT NULL,
    image_path VARCHAR(255) NOT NULL,
    uploaded_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_terrain_images_terrain
        FOREIGN KEY (terrain_id) REFERENCES terrains(id) ON DELETE CASCADE
) ENGINE=InnoDB;

ALTER TABLE terrains
    ADD CONSTRAINT fk_terrains_main_image
    FOREIGN KEY (main_image_id) REFERENCES terrain_images(id) ON DELETE CASCADE;

CREATE TABLE IF NOT EXISTS bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    terrain_id BIGINT NOT NULL,
    renter_id BIGINT NOT NULL,
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    status ENUM('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED', 'COMPLETED') NOT NULL DEFAULT 'PENDING',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bookings_terrain
        FOREIGN KEY (terrain_id) REFERENCES terrains(id) ON DELETE CASCADE,
    CONSTRAINT fk_bookings_renter
        FOREIGN KEY (renter_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL,
    payment_method VARCHAR(255) NOT NULL,
    amount_paid DECIMAL(10, 2) NOT NULL,
    payment_date DATETIME NOT NULL,
    status ENUM('PAID', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PAID',
    transaction_id VARCHAR(255) NULL,
    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reviews (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    terrain_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    rating INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_reviews_terrain
        FOREIGN KEY (terrain_id) REFERENCES terrains(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS favorites (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    terrain_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_favorites_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_favorites_terrain
        FOREIGN KEY (terrain_id) REFERENCES terrains(id) ON DELETE CASCADE,
    CONSTRAINT uq_favorites_user_terrain UNIQUE (user_id, terrain_id)
) ENGINE=InnoDB;

INSERT INTO users (name, email)
SELECT 'Field Owner', 'owner@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'owner@example.com');

INSERT INTO users (name, email)
SELECT 'Football Renter', 'renter@example.com'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'renter@example.com');
