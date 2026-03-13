-- MySQL schema for Smart Locker Reservation System

CREATE TABLE IF NOT EXISTS users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  phone VARCHAR(32) NOT NULL UNIQUE,
  full_name VARCHAR(120) NULL,
  role VARCHAR(16) NOT NULL,
  api_token VARCHAR(64) NULL UNIQUE,
  token_issued_at DATETIME NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS otp_codes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  code VARCHAR(10) NOT NULL,
  expires_at DATETIME NOT NULL,
  used_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  CONSTRAINT fk_otp_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS locations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  address VARCHAR(255) NULL
);

CREATE TABLE IF NOT EXISTS terminals (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  location_id BIGINT NOT NULL,
  terminal_code VARCHAR(64) NOT NULL,
  display_name VARCHAR(120) NULL,
  CONSTRAINT fk_terminal_location FOREIGN KEY (location_id) REFERENCES locations(id)
);

CREATE TABLE IF NOT EXISTS lockers (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  locker_number INT NOT NULL,
  size VARCHAR(16) NOT NULL,
  status VARCHAR(16) NOT NULL,
  terminal_id BIGINT NOT NULL,
  CONSTRAINT uq_terminal_locker UNIQUE (terminal_id, locker_number),
  CONSTRAINT fk_locker_terminal FOREIGN KEY (terminal_id) REFERENCES terminals(id)
);

CREATE TABLE IF NOT EXISTS reservations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  locker_id BIGINT NOT NULL,
  reservation_start DATETIME NOT NULL,
  reservation_end DATETIME NOT NULL,
  qr_code_data VARCHAR(128) NOT NULL UNIQUE,
  status VARCHAR(16) NOT NULL,
  created_at DATETIME NOT NULL,
  CONSTRAINT fk_res_user FOREIGN KEY (user_id) REFERENCES users(id),
  CONSTRAINT fk_res_locker FOREIGN KEY (locker_id) REFERENCES lockers(id)
);

CREATE INDEX idx_otp_user_created ON otp_codes (user_id, created_at);
CREATE INDEX idx_otp_expires ON otp_codes (expires_at);

CREATE INDEX idx_terminals_location ON terminals (location_id);
CREATE INDEX idx_lockers_terminal ON lockers (terminal_id);
CREATE INDEX idx_lockers_status ON lockers (status);

CREATE INDEX idx_res_user ON reservations (user_id);
CREATE INDEX idx_res_locker ON reservations (locker_id);
CREATE INDEX idx_res_status ON reservations (status);

