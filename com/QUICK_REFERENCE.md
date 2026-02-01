# 🔐 QUICK REFERENCE - PASSWORD ENCRYPTION IMPLEMENTATION

## Files Modified/Created

| File | Type | Description |
|------|------|-------------|
| `pom.xml` | Modified | Added BCrypt dependency |
| `src/main/java/example/utils/EncryptionUtil.java` | NEW | Encryption utility class |
| `src/main/java/example/controllers/MainController.java` | Modified | Updated login & register methods |
| `src/main/resources/example/fxml/libraryViewEncrypted.fxml` | NEW | Registration UI with encryption |
| `src/main/java/example/EncryptionTest.java` | NEW | Test class for encryption |
| `DATABASE_ENCRYPTION_SETUP.sql` | NEW | Database setup script |
| `ENCRYPTION_DOCUMENTATION.md` | NEW | Detailed documentation |
| `SETUP_GUIDE.md` | NEW | Setup & troubleshooting guide |

---

## Core Methods Added

### EncryptionUtil.java

```java
// Hash password dengan BCrypt
String hash = EncryptionUtil.hashPassword("MyPassword@123");
// Result: $2a$12$wMb/dImq9Yp5rMJgF.V.KedvFTkqq0MfWZRLXWUd6u3mCIVVH5gYe

// Verifikasi password
boolean valid = EncryptionUtil.verifyPassword("MyPassword@123", hash);
// Result: true

// Validasi kekuatan password
boolean strong = EncryptionUtil.isStrongPassword("MyPassword@123");
// Result: true
```

### MainController.java

```java
// Registrasi user baru dengan enkripsi
@FXML
private void handleRegisterUser() {
    // Automatically hashes password before saving
    // Uses BCrypt with cost factor 12
}

// Login dengan verifikasi hash
@FXML
private void handleLogin() {
    // Verifies password using BCrypt
    // TIDAK menggunakan plain text comparison
}

// Validasi kekuatan password
@FXML
private void validatePasswordStrength() {
    // Checks: length, uppercase, lowercase, digit, symbol
}
```

---

## Algoritma Enkripsi: BCrypt

### Karakteristik
- **Type**: Hash function (one-way, irreversible)
- **Cost Factor**: 12 (configurable)
- **Salt**: Auto-generated per hash
- **Output Length**: 60 characters
- **Time**: ~100ms per hash (cost factor 12)

### Hash Format
```
$2a$12$wMb/dImq9Yp5rMJgF.V.KedvFTkqq0MfWZRLXWUd6u3mCIVVH5gYe
|  |  |                          |                              |
|  |  |                          |__ Password hash
|  |  |__ Cost factor (12)
|  |____ Algorithm identifier (2a = BCrypt)
|_______ Version
```

### Keamanan
```
✓ NOT reversible (one-way function)
✓ Different salt per password (even same password = different hash)
✓ Slow computation (resistant to brute force)
✓ Adaptive cost factor (future-proof)
✓ Industry standard (used by major companies)
```

---

## Implementation Flow

### Registration Flow
```
User Input Password
        ↓
Validate Input (NIS, Nama, Password)
        ↓
Check Duplicate NIS
        ↓
Hash Password dengan BCrypt ← ENKRIPSI
        ↓
Save ke Database (dengan hash)
        ↓
Show Success Message
```

### Login Flow
```
User Input Password + NIS
        ↓
Query Database get Hash
        ↓
Verify dengan BCrypt ← VERIFIKASI
        ↓
Match? → YES: Grant Access
         NO: Show Error
```

---

## Configuration

### Maven Dependency (pom.xml)
```xml
<dependency>
    <groupId>org.mindrot</groupId>
    <artifactId>jbcrypt</artifactId>
    <version>0.4</version>
</dependency>
```

### BCrypt Cost Factor (EncryptionUtil.java)
```java
private static final int BCRYPT_COST = 12;
// Adjust based on performance needs
// 4-6: Fast (not secure enough)
// 10-12: Recommended (secure + acceptable speed)
// 14+: Very secure (slow, for high-security systems)
```

---

## Database Setup

```sql
-- Table structure
CREATE TABLE users (
    nis VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,  -- ← Min 60 chars for BCrypt
    is_admin BOOLEAN DEFAULT false,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Kolom password HARUS TYPE VARCHAR(255) untuk accommodate BCrypt hash
```

---

## Testing

### Run Tests
```bash
mvn exec:java -Dexec.mainClass="example.EncryptionTest"
```

### Manual Test (Java)
```java
import example.utils.EncryptionUtil;

// Test hashing
String password = "MyPass@123";
String hash = EncryptionUtil.hashPassword(password);
System.out.println(hash);  // $2a$12$...

// Test verification
boolean valid = EncryptionUtil.verifyPassword("MyPass@123", hash);
System.out.println(valid);  // true

boolean invalid = EncryptionUtil.verifyPassword("WrongPass", hash);
System.out.println(invalid);  // false
```

---

## Common Issues & Solutions

| Issue | Cause | Solution |
|-------|-------|----------|
| Password tidak cocok | Password column terlalu kecil | `ALTER TABLE users ALTER COLUMN password TYPE VARCHAR(255);` |
| Hash tidak terverifikasi | Menggunakan `equals()` bukan `verifyPassword()` | Gunakan `EncryptionUtil.verifyPassword()` |
| BCrypt tidak found | Dependency tidak terinstall | `mvn clean install` |
| Hashing terlalu lambat | Cost factor terlalu tinggi | Reduce cost factor (min 10) |
| Registrasi gagal | Password lemah | Gunakan password dengan 8+ char, uppercase, lowercase, digit, symbol |

---

## API Reference

### EncryptionUtil Methods

#### hashPassword(String password)
```java
/**
 * Hash password menggunakan BCrypt
 * @param password Password plaintext
 * @return BCrypt hash (60 chars)
 */
public static String hashPassword(String password)
```

#### verifyPassword(String password, String hash)
```java
/**
 * Verifikasi password dengan hash
 * @param password Password input
 * @param hash BCrypt hash dari database
 * @return true jika match, false jika tidak
 */
public static boolean verifyPassword(String password, String hash)
```

#### isStrongPassword(String password)
```java
/**
 * Validasi kekuatan password
 * Requirements: 8+ chars, uppercase, lowercase, digit, symbol
 * @param password Password to validate
 * @return true jika strong, false jika lemah
 */
public static boolean isStrongPassword(String password)
```

#### encryptWithPgcrypto(Connection, String, String)
```java
/**
 * Enkripsi data dengan pgcrypto PostgreSQL (optional)
 * Gunakan untuk data sensitif selain password
 * @param connection Database connection
 * @param data Data to encrypt
 * @param key Encryption key
 * @return Encrypted data
 */
public static String encryptWithPgcrypto(...)
```

---

## Migration Checklist

Jika migrasi dari plaintext password:

- [ ] Backup database
- [ ] Verify BCrypt dependency in pom.xml
- [ ] Update password column type to VARCHAR(255)
- [ ] Update MainController methods (login & register)
- [ ] Deploy EncryptionUtil class
- [ ] Test dengan EncryptionTest class
- [ ] Clear old plaintext passwords
- [ ] Instruct users to reset password
- [ ] Monitor login success rate

---

## Security Best Practices

✅ **DO**
- Hash password dengan BCrypt saat registrasi
- Verifikasi dengan `verifyPassword()` saat login
- Gunakan HTTPS untuk transmit password
- Implement rate limiting untuk login attempts
- Log failed login attempts
- Require strong password (atau implement complexity checker)

❌ **DON'T**
- Store plaintext password
- Use simple MD5 atau SHA hashing
- Send password in URL atau logs
- Store password in session/cookie
- Use same salt untuk multiple users
- Implement custom encryption (use proven algorithms)

---

## Performance Notes

### Hash Time (BCrypt Cost Factor 12)
- Single hash: ~100ms
- Verify: ~100ms (same time as hash)
- Database query: ~5-10ms

### Optimization Tips
- Cache verified password tokens (session)
- Use rate limiting untuk prevent brute force
- Consider async hashing untuk multiple registrations
- Monitor slow queries dalam database

---

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | Jan 31, 2026 | Initial implementation with BCrypt |

---

## Support & References

- **BCrypt Paper**: https://en.wikipedia.org/wiki/Bcrypt
- **OWASP Password**: https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html
- **jbcrypt GitHub**: https://github.com/jeremyh/jbcrypt
- **PostgreSQL pgcrypto**: https://www.postgresql.org/docs/current/pgcrypto.html

---

**Generated**: January 31, 2026
**Status**: Ready for Production
**Last Reviewed**: January 31, 2026
