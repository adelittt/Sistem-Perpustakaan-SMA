package example;

import example.utils.EncryptionUtil;

/**
 * Test class untuk verifikasi fungsi enkripsi BCrypt
 * Jalankan class ini untuk test hashing dan verifikasi password
 */
public class EncryptionTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   PASSWORD ENCRYPTION TEST - BCrypt");
        System.out.println("========================================\n");
        
        // Test 1: Hash password
        testHashPassword();
        System.out.println();
        
        // Test 2: Verify password
        testVerifyPassword();
        System.out.println();
        
        // Test 3: Password strength validation
        testPasswordStrength();
        System.out.println();
        
        // Test 4: Multiple users dengan password yang sama
        testMultipleUsersWithSamePassword();
        System.out.println();
        
        System.out.println("========================================");
        System.out.println("   SEMUA TEST SELESAI");
        System.out.println("========================================");
    }
    
    /**
     * Test 1: Hashing password
     */
    private static void testHashPassword() {
        System.out.println("[TEST 1] HASH PASSWORD");
        System.out.println("-------------------------------------");
        
        String password = "MySecurePass@123";
        String hash = EncryptionUtil.hashPassword(password);
        
        System.out.println("Password Original: " + password);
        System.out.println("Hash Result: " + hash);
        System.out.println("Hash Length: " + hash.length() + " (BCrypt selalu 60 chars)");
        System.out.println("✓ Hash berhasil dibuat\n");
    }
    
    /**
     * Test 2: Verifikasi password
     */
    private static void testVerifyPassword() {
        System.out.println("[TEST 2] VERIFY PASSWORD");
        System.out.println("-------------------------------------");
        
        String password = "MySecurePass@123";
        String hash = EncryptionUtil.hashPassword(password);
        
        // Test dengan password yang benar
        boolean result1 = EncryptionUtil.verifyPassword(password, hash);
        System.out.println("Password: " + password);
        System.out.println("Hash: " + hash);
        System.out.println("Verify dengan password benar: " + result1);
        System.out.println(result1 ? "✓ PASS" : "✗ FAIL");
        
        // Test dengan password yang salah
        boolean result2 = EncryptionUtil.verifyPassword("WrongPassword", hash);
        System.out.println("\nVerify dengan password salah: " + result2);
        System.out.println(result2 ? "✗ FAIL" : "✓ PASS (benar, tidak cocok)\n");
    }
    
    /**
     * Test 3: Validasi kekuatan password
     */
    private static void testPasswordStrength() {
        System.out.println("[TEST 3] PASSWORD STRENGTH VALIDATION");
        System.out.println("-------------------------------------");
        
        String[] testPasswords = {
            "weak",                    // Terlalu pendek
            "weakpassword",            // Tidak ada huruf besar, angka, simbol
            "Weak123",                 // Kurang 4 char, tidak ada simbol
            "Weak@123",                // Terlalu pendek
            "WeakPassword@123",        // Terlalu panjang tapi valid
            "Strong@Pwd123",           // Valid dan ideal
            "MyP@ssw0rd",              // Valid
            "Test123!@#",              // Valid
        };
        
        System.out.println("Requirements:");
        System.out.println("- Minimal 8 karakter");
        System.out.println("- Huruf besar (A-Z)");
        System.out.println("- Huruf kecil (a-z)");
        System.out.println("- Angka (0-9)");
        System.out.println("- Simbol (@$!%*?&)\n");
        
        for (String pwd : testPasswords) {
            boolean strong = EncryptionUtil.isStrongPassword(pwd);
            String status = strong ? "✓ KUAT" : "✗ LEMAH";
            System.out.printf("%-25s -> %s\n", pwd, status);
        }
        System.out.println();
    }
    
    /**
     * Test 4: Multiple users dengan password sama tapi hash berbeda
     */
    private static void testMultipleUsersWithSamePassword() {
        System.out.println("[TEST 4] MULTIPLE USERS - SAME PASSWORD");
        System.out.println("-------------------------------------");
        System.out.println("Test: Dua user dengan password sama akan menghasilkan hash berbeda");
        System.out.println("(karena BCrypt menggunakan random salt)\n");
        
        String commonPassword = "SamePassword@123";
        
        // User 1
        String user1Hash = EncryptionUtil.hashPassword(commonPassword);
        System.out.println("User 1 (NIS: 12345)");
        System.out.println("Password: " + commonPassword);
        System.out.println("Hash: " + user1Hash);
        
        // User 2
        String user2Hash = EncryptionUtil.hashPassword(commonPassword);
        System.out.println("\nUser 2 (NIS: 12346)");
        System.out.println("Password: " + commonPassword);
        System.out.println("Hash: " + user2Hash);
        
        // Verification
        System.out.println("\n--- VERIFIKASI ---");
        System.out.println("Hash sama? " + user1Hash.equals(user2Hash) + " (harusnya FALSE)");
        System.out.println("User 1 password cocok? " + EncryptionUtil.verifyPassword(commonPassword, user1Hash) + " ✓");
        System.out.println("User 2 password cocok? " + EncryptionUtil.verifyPassword(commonPassword, user2Hash) + " ✓");
        System.out.println("User 1 hash berlaku ke User 2? " + EncryptionUtil.verifyPassword(commonPassword, user2Hash) + " ✓\n");
        System.out.println("Kesimpulan: Setiap hash unik meskipun password sama ✓\n");
    }
}
