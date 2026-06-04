package com.webme.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class AesEncryptionServiceTest {

    // 32-byte AES-256 key, Base64-encoded
    private static final String KEY_BASE64 = Base64.getEncoder().encodeToString(
            "12345678901234567890123456789012".getBytes());

    private AesEncryptionService encryptionService;

    @BeforeEach
    void setUp() {
        encryptionService = new AesEncryptionService(KEY_BASE64);
    }

    @Test
    void isEnabled_returnsTrue_whenKeyProvided() {
        assertTrue(encryptionService.isEnabled());
    }

    @Test
    void isEnabled_returnsFalse_whenNoKey() {
        AesEncryptionService disabled = new AesEncryptionService("");
        assertFalse(disabled.isEnabled());
    }

    @Test
    void encrypt_decrypt_roundtrip_preservesPlaintext() {
        String original = "Hello, World!";
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    void encrypt_decrypt_roundtrip_withUnicode() {
        String original = "你好世界 こんにちは مرحبا";
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    void encrypt_decrypt_roundtrip_withEmptyString() {
        String original = "";
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    void encrypt_decrypt_roundtrip_withLongText() {
        String original = "A".repeat(10_000);
        String encrypted = encryptionService.encrypt(original);
        String decrypted = encryptionService.decrypt(encrypted);

        assertEquals(original, decrypted);
    }

    @Test
    void encrypt_returnsNull_forNullInput() {
        assertNull(encryptionService.encrypt(null));
    }

    @Test
    void decrypt_returnsNull_forNullInput() {
        assertNull(encryptionService.decrypt(null));
    }

    @Test
    void encrypt_differentInputs_produceDifferentCiphertexts() {
        String encrypted1 = encryptionService.encrypt("message one");
        String encrypted2 = encryptionService.encrypt("message two");

        assertNotEquals(encrypted1, encrypted2,
                "Different plaintexts should produce different ciphertexts");
    }

    @Test
    void encrypt_sameInput_producesDifferentCiphertexts_dueToRandomIV() {
        // GCM uses a random IV, so encrypting the same plaintext twice
        // should yield different ciphertexts
        String plaintext = "same message";
        String encrypted1 = encryptionService.encrypt(plaintext);
        String encrypted2 = encryptionService.encrypt(plaintext);

        assertNotEquals(encrypted1, encrypted2,
                "Same plaintext encrypted twice should produce different ciphertexts due to random IV");
    }

    @Test
    void decrypt_withWrongKey_throwsException() {
        String encrypted = encryptionService.encrypt("secret data");

        // Create a service with a different key
        String wrongKeyBase64 = Base64.getEncoder().encodeToString(
                "abcdefghijklmnopqrstuvwxyz012345".getBytes());
        AesEncryptionService wrongKeyService = new AesEncryptionService(wrongKeyBase64);

        assertThrows(IllegalStateException.class,
                () -> wrongKeyService.decrypt(encrypted),
                "Decrypting with wrong key should throw IllegalStateException");
    }

    @Test
    void decrypt_withCorruptedCiphertext_throwsException() {
        String encrypted = encryptionService.encrypt("test");
        // Corrupt the ciphertext by modifying the Base64 content
        String corrupted = encrypted.substring(0, encrypted.length() - 4) + "XXXX";

        assertThrows(IllegalStateException.class,
                () -> encryptionService.decrypt(corrupted));
    }

    @Test
    void decrypt_withTooShortCiphertext_throwsException() {
        // A valid Base64 string that decodes to fewer than IV_LENGTH (12) bytes
        String tooShort = Base64.getEncoder().encodeToString(new byte[8]);

        assertThrows(IllegalStateException.class,
                () -> encryptionService.decrypt(tooShort));
    }

    @Test
    void encrypt_returnsBase64EncodedString() {
        String encrypted = encryptionService.encrypt("test");
        // Should be valid Base64
        assertDoesNotThrow(() -> Base64.getDecoder().decode(encrypted),
                "Encrypted output should be valid Base64");
    }

    @Test
    void constructor_rejectsInvalidKeyLength() {
        // 10 bytes is not a valid AES key length (must be 16, 24, or 32)
        String invalidKey = Base64.getEncoder().encodeToString(new byte[10]);

        assertThrows(IllegalArgumentException.class,
                () -> new AesEncryptionService(invalidKey));
    }

    @Test
    void constructor_accepts16ByteKey() {
        String key16 = Base64.getEncoder().encodeToString("1234567890123456".getBytes());
        AesEncryptionService service = new AesEncryptionService(key16);
        assertTrue(service.isEnabled());

        String encrypted = service.encrypt("test");
        assertEquals("test", service.decrypt(encrypted));
    }

    @Test
    void constructor_accepts24ByteKey() {
        String key24 = Base64.getEncoder().encodeToString("123456789012345678901234".getBytes());
        AesEncryptionService service = new AesEncryptionService(key24);
        assertTrue(service.isEnabled());

        String encrypted = service.encrypt("test");
        assertEquals("test", service.decrypt(encrypted));
    }

    @Test
    void disabledService_passesThroughPlaintext() {
        AesEncryptionService disabled = new AesEncryptionService("");

        String text = "plain text";
        assertEquals(text, disabled.encrypt(text),
                "Disabled service should return plaintext as-is");
        assertEquals(text, disabled.decrypt(text),
                "Disabled service should return ciphertext as-is");
    }

    @Test
    void disabledService_passesThroughNull() {
        AesEncryptionService disabled = new AesEncryptionService("");
        assertNull(disabled.encrypt(null));
        assertNull(disabled.decrypt(null));
    }
}
