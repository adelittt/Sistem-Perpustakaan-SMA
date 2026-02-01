# 📚 SETUP GUIDE - ENKRIPSI PASSWORD SISTEM LIBRARY

## 🎯 Overview

Sistem Library Anda telah diupdate dengan enkripsi password menggunakan **BCrypt**. Fitur ini melindungi password user dengan hashing one-way yang tidak bisa di-reverse.

---

## 📦 Komponen yang Ditambahkan

### 1. **EncryptionUtil.java**
- Location: `src/main/java/example/utils/EncryptionUtil.java`
- Fungsi: Utility class untuk semua operasi enkripsi
- Methods:
  - `hashPassword()` - Hash password dengan BCrypt
  - `verifyPassword()` - Verifikasi password dengan hash
  - `isStrongPassword()` - Validasi kekuatan password
  - `encryptWithPgcrypto()` - Enkripsi data dengan pgcrypto (optional)

### 2. **BCrypt Dependency**
- Dependency: `org.mindrot:jbcrypt:0.4`
- Added to: `pom.xml`
- Install with: `mvn clean install`

### 3. **MainController Updates**
- Added method: `handleRegisterUser()`
- Added method: `validatePasswordStrength()`
- Added method: `showRegistrationPanel()`
- Added method: `showLoginPanel()`
- Updated method: `handleLogin()` - sekarang menggunakan BCrypt verify

### 4. **Registration UI (Optional)**
- File: `src/main/resources/example/fxml/libraryViewEncrypted.fxml`
- Fitur: Registration panel dengan enkripsi password BCrypt

### 5. **Database Setup Script**
- File: `DATABASE_ENCRYPTION_SETUP.sql`
- Berisi: SQL untuk setup table users dengan password hash

### 6. **Test Class**
- File: `src/main/java/example/EncryptionTest.java`
- Gunakan untuk: Testing enkripsi dan verifikasi

---

## 🚀 Quick Start

### Step 1: Install Dependencies
```bash
cd c:\latihan\com
mvn clean install
```

### Step 2: Setup Database
```sql
-- Buka PostgreSQL command line
psql -U postgres -d perpus

-- Jalankan DATABASE_ENCRYPTION_SETUP.sql
-- Copy-paste isi file tersebut atau:
\i 'path/to/DATABASE_ENCRYPTION_SETUP.sql'
```

### Step 3: Update Table Users (jika sudah ada)
```sql
-- Pastikan kolom password dapat menyimpan BCrypt hash (255 chars)
ALTER TABLE users ALTER COLUMN password TYPE VARCHAR(255);

-- Jika user lama masih ada dengan plaintext password, harus di-hash ulang
-- ATAU delete dan buat user baru
```

### Step 4: Test Enkripsi
```bash
# Buka terminal di direktori project
# Jalankan test class
mvn exec:java -Dexec.mainClass="example.EncryptionTest"
```

### Step 5: Jalankan Aplikasi
```bash
mvn javafx:run
```

---

## 💻 Usage Examples

### Registrasi User Baru (dengan Enkripsi Automatic)

```java
// Handler di MainController
@FXML
private void handleRegisterUser() {
    // Input dari form
    String nis = tfRegisNIS.getText();        // "12345"
    String nama = tfRegisNama.getText();      // "John Doe"
    String password = pfRegisPass.getText();  // "MyPass@123"
    
    // Password otomatis di-hash dengan BCrypt
    String hashedPassword = EncryptionUtil.hashPassword(password);
    
    // Simpan ke database: INSERT INTO users (nis, nama, password) 
    // VALUES (?, ?, hashedPassword)
}
```

### Login dengan Verifikasi Hash

```java
// Handler di MainController
@FXML
private void handleLogin() {
    String nis = tfLoginNIS.getText();        // "12345"
    String password = pfLoginPass.getText();  // "MyPass@123"
    
    // Query database untuk dapat hash
    String dbHash = getHashFromDatabase(nis);
    
    // Verifikasi password input dengan hash
    if (EncryptionUtil.verifyPassword(password, dbHash)) {
        // Login berhasil
        showPanel(panelUser);
    } else {
        // Login gagal
        showAlert("Password salah!");
    }
}
```

### Validasi Kekuatan Password

```java
// Handler untuk validasi saat input password
@FXML
private void validatePasswordStrength() {
    String password = pfRegisPass.getText();  // "MyPass@123"
    
    if (EncryptionUtil.isStrongPassword(password)) {
        showAlert("Password Anda sangat aman!");
    } else {
        showAlert("Password terlalu lemah!");
    }
}
```

---

## 🔐 Security Features

### BCrypt Advantages
✅ **Slow Hash Function** - Resistant to brute force attacks
✅ **Built-in Salt** - Automatic salt generation
✅ **Cost Factor** - Configurable (default: 12)
✅ **Future-proof** - Adaptif terhadap peningkatan hardware
✅ **Industry Standard** - Digunakan di enterprise systems

### Password Requirements (Optional)
```
✓ Minimal 8 karakter
✓ Mengandung huruf besar (A-Z)
✓ Mengandung huruf kecil (a-z)
✓ Mengandung angka (0-9)
✓ Mengandung simbol (@$!%*?&)
```

---

## 📊 Database Schema

```sql
CREATE TABLE users (
    nis VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100),
    password VARCHAR(255),        -- BCrypt hash (60 chars)
    is_admin BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Pastikan password column >= 255 karakter
-- BCrypt hash selalu 60 karakter, tapi beri buffer untuk masa depan
```

---

## 🧪 Testing

### Run Encryption Tests
```bash
mvn exec:java -Dexec.mainClass="example.EncryptionTest"
```

### Expected Output
```
========================================
   PASSWORD ENCRYPTION TEST - BCrypt
========================================

[TEST 1] HASH PASSWORD
-------------------------------------
Password Original: MySecurePass@123
Hash Result: $2a$12$wMb/dImq9Yp5rMJgF.V.KedvFTkqq0MfWZRLXWUd6u3mCIVVH5gYe
Hash Length: 60 (BCrypt selalu 60 chars)
✓ Hash berhasil dibuat
...
```

---

## ⚠️ IMPORTANT - Migration dari Plain Text Password

Jika aplikasi lama menggunakan plain text password, HARUS di-migrate:

### Option 1: Delete dan Buat User Baru
```sql
-- Hapus semua user lama
DELETE FROM users;

-- Users harus membuat akun baru dengan password terenkripsi
```

### Option 2: Hash Existing Passwords (Jika ada banyak user)
```sql
-- TIDAK BISA dilakukan di database, HARUS di aplikasi Java
-- Karena BCrypt memerlukan random salt yang diproses di Java

-- Langkah:
-- 1. Export semua users ke CSV dengan password plaintext
-- 2. Buat script Java untuk hash semua password
-- 3. Update database dengan hash result
-- 4. Delete file CSV untuk security
```

---

## 🔧 Configuration

### Mengubah BCrypt Cost Factor
Lokasi: `EncryptionUtil.java` line 13
```java
private static final int BCRYPT_COST = 12;
// Range: 4-31
// 10: ~10ms
// 12: ~100ms (recommended)
// 14: ~1000ms
// Semakin tinggi = lebih aman tapi lebih lambat
```

---

## 📝 File Checklist

- ✅ `pom.xml` - BCrypt dependency added
- ✅ `src/main/java/example/utils/EncryptionUtil.java` - Encryption utility
- ✅ `src/main/java/example/controllers/MainController.java` - Updated login & register
- ✅ `src/main/resources/example/fxml/libraryViewEncrypted.fxml` - Registration UI
- ✅ `src/main/java/example/EncryptionTest.java` - Test class
- ✅ `DATABASE_ENCRYPTION_SETUP.sql` - Database setup script
- ✅ `ENCRYPTION_DOCUMENTATION.md` - Detailed documentation

---

## 🆘 Troubleshooting

### Error: "org.mindrot.jbcrypt cannot be resolved"
```bash
# Solution: Run maven install
mvn clean install
```

### Error: "Password tidak cocok saat login"
- Pastikan password di-hash saat registrasi
- Pastikan login menggunakan `verifyPassword()` bukan `equals()`
- Check database kolom password bisa menyimpan 60+ characters

### Error: "Duplicate password hash"
- NORMAL! BCrypt menggunakan random salt, hash selalu berbeda untuk password sama
- Ini FITUR keamanan, bukan bug

### pgcrypto not available
```sql
-- Install extension
CREATE EXTENSION pgcrypto;

-- Verify
SELECT pgp_sym_encrypt('test', 'key');
```

---

## 📚 References

- **BCrypt**: https://en.wikipedia.org/wiki/Bcrypt
- **jbcrypt**: https://www.mindrot.org/projects/jbcrypt/
- **Password Security**: https://owasp.org/www-community/attacks/Password_Spraying_Attack
- **pgcrypto**: https://www.postgresql.org/docs/current/pgcrypto.html

---

## 🎓 Learning Resources

### Konsep Enkripsi Password
```
Plain Text Password
      ↓
Hash dengan BCrypt + Random Salt
      ↓
Output: Hash (60 chars, one-way function)
      ↓
Simpan di database
```

### Saat Login
```
User Input Password
      ↓
Get Hash dari database
      ↓
Compare dengan bcrypt.verify()
      ↓
Grant akses jika match
```

### Why BCrypt?
- ✓ Slow function (takes time to compute)
- ✓ Built-in salt (prevents rainbow tables)
- ✓ Adaptive cost (resistant to future hardware improvements)
- ✓ Industry standard (trusted by security experts)

---

**Last Updated**: January 31, 2026
**Status**: ✅ Ready for Production
**Support**: Contact library admin for issues
