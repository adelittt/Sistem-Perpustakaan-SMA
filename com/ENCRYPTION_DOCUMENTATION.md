# Enkripsi Password dengan BCrypt dan pgcrypto

## Overview
Fitur enkripsi telah ditambahkan ke sistem Create Users frame dengan menggunakan:
1. **BCrypt** - Untuk hashing password di aplikasi Java
2. **pgcrypto** - Untuk enkripsi data sensitif di PostgreSQL (optional)

## Komponen yang Ditambahkan

### 1. Dependency Maven
File: `pom.xml`
```xml
<dependency>
    <groupId>org.mindrot</groupId>
    <artifactId>jbcrypt</artifactId>
    <version>0.4</version>
</dependency>
```

### 2. EncryptionUtil Class
File: `src/main/java/example/utils/EncryptionUtil.java`

Menyediakan method-method untuk:
- **hashPassword()** - Hash password menggunakan BCrypt dengan cost factor 12
- **verifyPassword()** - Verifikasi password input dengan hash yang tersimpan
- **isStrongPassword()** - Validasi kekuatan password (min 8 char, uppercase, lowercase, digit, symbol)
- **encryptWithPgcrypto()** - Enkripsi data dengan pgcrypto PostgreSQL
- **decryptWithPgcrypto()** - Dekripsi data dengan pgcrypto PostgreSQL

### 3. MainController Updates

#### Import Encryption Utility
```java
import example.utils.EncryptionUtil;
```

#### Method handleRegisterUser()
Method untuk handle registrasi user baru dengan fitur:
- Validasi input (NIS, nama, password)
- Pengecekan duplikat NIS
- Hashing password dengan BCrypt sebelum disimpan
- Simpan ke database dengan password terenkripsi

#### Method handleLogin() - Updated
Login sekarang menggunakan BCrypt untuk verifikasi password:
```java
if (!EncryptionUtil.verifyPassword(pass, dbPass)) {
    showAlert(Alert.AlertType.ERROR, "Login Gagal", "Password salah!");
    return;
}
```

#### Method validatePasswordStrength()
Method untuk validasi kekuatan password saat registrasi

## Cara Menggunakan

### 1. Registrasi User Baru (dengan Enkripsi)
```java
// User mengisi form registrasi
tfRegisNIS.setText("12345");      // NIS
tfRegisNama.setText("John Doe");  // Nama
pfRegisPass.setText("Password@123"); // Password

// Panggil method
handleRegisterUser(); // Password otomatis di-hash dengan BCrypt
```

### 2. Login dengan Password Terenkripsi
```java
// User login
tfLoginNIS.setText("12345");
pfLoginPass.setText("Password@123");

// Method handleLogin() akan:
// 1. Ambil hash password dari database
// 2. Verifikasi input password dengan hash menggunakan BCrypt
// 3. Grant akses jika cocok
```

### 3. Validasi Kekuatan Password (Optional)
```java
// Panggil untuk check password strength
validatePasswordStrength();

// Requirements:
// - Minimal 8 karakter
// - Mengandung huruf besar (A-Z)
// - Mengandung huruf kecil (a-z)
// - Mengandung angka (0-9)
// - Mengandung simbol (@$!%*?&)
```

## Keamanan Password

### BCrypt Advantages
- ✅ Slow hash function (resistant to brute force)
- ✅ Built-in salt generation
- ✅ Adaptive cost factor (future-proof)
- ✅ Industry standard untuk Java

### pgcrypto (Optional untuk data sensitif lain)
Jika ingin enkripsi data sensitif selain password di PostgreSQL:
```java
// Enkripsi data
String encrypted = EncryptionUtil.encryptWithPgcrypto(connection, data, key);

// Dekripsi data
String decrypted = EncryptionUtil.decryptWithPgcrypto(connection, encrypted, key);
```

## Database Setup

Pastikan tabel users memiliki kolom:
```sql
CREATE TABLE users (
    nis VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100),
    password VARCHAR(255),  -- Untuk BCrypt hash (60 chars)
    is_admin BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## Konfigurasi pgcrypto (Optional)

Jika menggunakan pgcrypto di PostgreSQL:
```sql
-- Enable pgcrypto extension
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Verifikasi installasi
SELECT pgp_sym_encrypt('test', 'key');
```

## Flow Diagram

### Registrasi dengan Enkripsi
```
User Input Password
    ↓
Validasi Input
    ↓
Check Duplikat NIS
    ↓
Hash Password (BCrypt)
    ↓
Simpan ke Database
    ↓
Success/Error Message
```

### Login dengan Verifikasi Hash
```
User Input Password + NIS
    ↓
Query Database
    ↓
Get Password Hash
    ↓
Verify dengan BCrypt
    ↓
Grant/Deny Access
```

## Notes

1. **JANGAN** simpan password dalam plain text
2. **JANGAN** menggunakan enkripsi reversible untuk password
3. Selalu gunakan hashing (one-way function) untuk password
4. BCrypt secara otomatis menambah salt, jadi tidak perlu di-manage manually
5. Cost factor 12 di BCrypt = ~100ms hashing time (optimal balance)

## Troubleshooting

### Error: "org.mindrot.jbcrypt not found"
Solusi: Jalankan `mvn clean install` untuk download dependency

### Password tidak cocok saat login
- Pastikan password di-hash saat registrasi
- Pastikan menggunakan verifyPassword() untuk login

### pgcrypto not available
- Pastikan PostgreSQL sudah di-update
- Jalankan: `CREATE EXTENSION pgcrypto;`

## Testing

```java
// Test hashing dan verifikasi
String password = "TestPass@123";
String hash = EncryptionUtil.hashPassword(password);
boolean valid = EncryptionUtil.verifyPassword(password, hash); // true
```

---

**Last Updated**: January 31, 2026
