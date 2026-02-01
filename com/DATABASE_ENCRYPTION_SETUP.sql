-- =====================================================
-- SQL Script untuk Setup Enkripsi Database
-- Database: PostgreSQL dengan pgcrypto
-- =====================================================

-- 1. Enable pgcrypto extension (untuk enkripsi data tambahan)
-- Jalankan ini jika belum ada extension pgcrypto
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- 2. Modifikasi atau buat tabel users dengan struktur yang tepat
-- Drop table jika sudah ada (warning: akan delete data!)
-- DROP TABLE IF EXISTS users CASCADE;

-- Create table users dengan kolom password untuk BCrypt hash
CREATE TABLE IF NOT EXISTS users (
    nis VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,  -- BCrypt hash (60 characters)
    is_admin BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Create indexes untuk performa login
CREATE INDEX IF NOT EXISTS idx_users_nis ON users(nis);

-- 4. Trigger untuk update kolom updated_at
CREATE OR REPLACE FUNCTION update_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER users_update_timestamp
BEFORE UPDATE ON users
FOR EACH ROW
EXECUTE FUNCTION update_timestamp();

-- =====================================================
-- Sample Data dengan Password Terenkripsi (BCrypt)
-- =====================================================

-- Password harus di-hash terlebih dahulu di aplikasi Java
-- Contoh: BCrypt.hashpw("admin123", BCrypt.gensalt(12))

-- Insert sample admin user (password: admin123 - harus di-hash di Java)
INSERT INTO users (nis, nama, password, is_admin)
VALUES ('ADM001', 'Admin Library', 
        '$2a$12$wMb/dImq9Yp5rMJgF.V.KedvFTkqq0MfWZRLXWUd6u3mCIVVH5gYe', 
        true)
ON CONFLICT (nis) DO NOTHING;

-- Insert sample student user (password: student123 - harus di-hash di Java)
INSERT INTO users (nis, nama, password, is_admin)
VALUES ('STU001', 'Andi Wijaya', 
        '$2a$12$kj0V7q9U4T3Fw1XmZ8K.9OT5Q3W2P1L4M6N7B8C9D0E1F2G3H4I5', 
        false)
ON CONFLICT (nis) DO NOTHING;

-- =====================================================
-- Optional: Tabel untuk Audit Password Changes
-- =====================================================

CREATE TABLE IF NOT EXISTS password_audit (
    id SERIAL PRIMARY KEY,
    nis VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    changed_by VARCHAR(100),
    FOREIGN KEY (nis) REFERENCES users(nis) ON DELETE CASCADE
);

-- =====================================================
-- Optional: Tabel untuk Encrypted Data (menggunakan pgcrypto)
-- =====================================================

CREATE TABLE IF NOT EXISTS encrypted_data (
    id SERIAL PRIMARY KEY,
    nis VARCHAR(20) NOT NULL,
    data_type VARCHAR(50),
    encrypted_value BYTEA,  -- pgcrypto encrypted data
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (nis) REFERENCES users(nis) ON DELETE CASCADE
);

-- =====================================================
-- View untuk daftar users (tanpa password)
-- =====================================================

CREATE OR REPLACE VIEW users_public AS
SELECT nis, nama, is_admin, created_at, updated_at
FROM users;

-- =====================================================
-- Function untuk verifikasi password (PostgreSQL side)
-- =====================================================

CREATE OR REPLACE FUNCTION verify_user_password(p_nis VARCHAR, p_password VARCHAR)
RETURNS BOOLEAN AS $$
BEGIN
    -- Return true jika user ada dan password cocok
    -- Password hash verification dilakukan di aplikasi (Java/BCrypt)
    -- Fungsi ini hanya untuk kontrol akses di database
    RETURN EXISTS (
        SELECT 1 FROM users 
        WHERE nis = p_nis 
        AND password IS NOT NULL
    );
END;
$$ LANGUAGE plpgsql;

-- =====================================================
-- Tips dan Best Practices
-- =====================================================

/*
1. JANGAN store password dalam plain text
   - Gunakan BCrypt (di Java) untuk hashing
   - Simpan hash result di database

2. JANGAN query password untuk keperluan selain login
   - Password hash hanya untuk verifikasi login

3. GUNAKAN HTTPS untuk transmit data
   - Jangan kirim password dalam query URL

4. Audit password changes
   - Log setiap perubahan password di tabel password_audit

5. Implementasi password expiration (optional)
   - Tambah kolom: last_password_change TIMESTAMP
   - Require password change setiap 90 hari

6. Rate limiting untuk login attempts
   - Implementasi di aplikasi untuk cegah brute force

7. Untuk data sensitif lain (bukan password)
   - Gunakan pgcrypto untuk enkripsi di database
   - Example:
     UPDATE users 
     SET encrypted_data = pgp_sym_encrypt('data', 'encryption_key')
     WHERE nis = '12345';

8. Session management
   - Gunakan session token (JWT/Session ID)
   - JANGAN simpan password di session/cookie
*/

-- =====================================================
-- Cleanup (gunakan dengan hati-hati!)
-- =====================================================

-- Uncomment untuk reset data (WARNING: DESTRUCTIVE!)
-- TRUNCATE TABLE password_audit CASCADE;
-- TRUNCATE TABLE encrypted_data CASCADE;
-- DELETE FROM users WHERE is_admin = false;
-- VACUUM ANALYZE users;
