-- Sample seed data

INSERT INTO locations (id, name, address) VALUES
  (1, 'Downtown Mall', '123 Main St'),
  (2, 'Airport T1', 'Terminal 1, Arrivals');

INSERT INTO terminals (id, location_id, terminal_code, display_name) VALUES
  (1, 1, 'DTM-01', 'Downtown Mall - Entrance A'),
  (2, 1, 'DTM-02', 'Downtown Mall - Food Court'),
  (3, 2, 'APT1-01', 'Airport T1 - Arrivals');

-- Lockers for terminal 1
INSERT INTO lockers (id, locker_number, size, status, terminal_id) VALUES
  (1, 1, 'SMALL', 'AVAILABLE', 1),
  (2, 2, 'SMALL', 'AVAILABLE', 1),
  (3, 3, 'MEDIUM', 'AVAILABLE', 1),
  (4, 4, 'LARGE', 'AVAILABLE', 1);

-- Lockers for terminal 2
INSERT INTO lockers (id, locker_number, size, status, terminal_id) VALUES
  (5, 1, 'SMALL', 'AVAILABLE', 2),
  (6, 2, 'MEDIUM', 'AVAILABLE', 2),
  (7, 3, 'LARGE', 'AVAILABLE', 2);

-- Lockers for terminal 3
INSERT INTO lockers (id, locker_number, size, status, terminal_id) VALUES
  (8, 1, 'SMALL', 'AVAILABLE', 3),
  (9, 2, 'SMALL', 'AVAILABLE', 3),
  (10, 3, 'MEDIUM', 'AVAILABLE', 3);

-- Users (admin + sample user)
INSERT INTO users (id, phone, full_name, role, api_token, token_issued_at, created_at) VALUES
  (1, '+15550000001', 'System Admin', 'ADMIN', NULL, NULL, NOW()),
  (2, '+15550000002', 'Test User', 'USER', NULL, NULL, NOW());

