package com.webme.security;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AesEncryptionService {

    private static final Logger log = LoggerFactory.getLogger(AesEncryptionService.class);

    private static final String ALGORITHM = "AES";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int GCM_TAG_LENGTH = 128;
    private static final int IV_LENGTH = 12;

    private final SecretKey key;
    private final boolean enabled;
    private final SecureRandom secureRandom = new SecureRandom();

    public AesEncryptionService(@Value("${aes.key-base64:}") String keyBase64) {
        if (StringUtils.hasText(keyBase64)) {
            byte[] decoded = Base64.getDecoder().decode(keyBase64);
            if (decoded.length != 16 && decoded.length != 24 && decoded.length != 32) {
                throw new IllegalArgumentException("AES key length must be 16/24/32 bytes (128/192/256 bits)");
            }
            this.key = new SecretKeySpec(decoded, ALGORITHM);
            this.enabled = true;
            log.info("AES encryption enabled, key length: {} bits", decoded.length * 8);
        } else {
            this.key = null;
            this.enabled = false;
            log.warn("aes.key-base64 not configured");
        }
    }

    public String encrypt(String plainText) {
        if (plainText == null) {
            return null;
        }
        if (!enabled) {
            return plainText;
        }
        try {
            byte[] iv = new byte[IV_LENGTH];
            secureRandom.nextBytes(iv);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, key, spec);
            byte[] cipherBytes = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

            ByteBuffer buffer = ByteBuffer.allocate(IV_LENGTH + cipherBytes.length);
            buffer.put(iv);
            buffer.put(cipherBytes);
            return Base64.getEncoder().encodeToString(buffer.array());
        } catch (Exception ex) {
            throw new IllegalStateException("AES encryption failed", ex);
        }
    }

    public String decrypt(String cipherText) {
        if (cipherText == null) {
            return null;
        }
        if (!enabled) {
            return cipherText;
        }
        try {
            byte[] allBytes = Base64.getDecoder().decode(cipherText);
            if (allBytes.length < IV_LENGTH) {
                throw new IllegalArgumentException("Invalid cipher text format");
            }
            ByteBuffer buffer = ByteBuffer.wrap(allBytes);
            byte[] iv = new byte[IV_LENGTH];
            buffer.get(iv);
            byte[] cipherBytes = new byte[buffer.remaining()];
            buffer.get(cipherBytes);

            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, key, spec);
            byte[] plainBytes = cipher.doFinal(cipherBytes);
            return new String(plainBytes, StandardCharsets.UTF_8);
        } catch (Exception ex) {
            throw new IllegalStateException("AES decryption failed", ex);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }
}
