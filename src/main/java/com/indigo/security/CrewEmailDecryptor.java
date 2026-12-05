package com.indigo.security;

import com.indigo.config.CrewApiProperties;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.Arrays;
import java.util.Base64;

@Slf4j
@Component
@RequiredArgsConstructor
public class CrewEmailDecryptor {
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH = 16;
    private final CrewApiProperties properties;
    private SecretKeySpec secretKey;

    @PostConstruct
    void initializeSecretKey() {
        String key = properties.getEmailEncryptionKey();
        if (key == null || key.isBlank() || key.getBytes(StandardCharsets.UTF_8).length != 32) {
            if (properties.isEnabled()) {
                log.warn("Crew email decryption unavailable: encryption key must be 32 UTF-8 bytes");
            }
            return;
        }
        secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
    }

    public boolean isAvailable() {
        return secretKey != null;
    }

    public String decrypt(String encryptedValue, String crewId) {
        if (!isAvailable() || encryptedValue == null || encryptedValue.isBlank()) {
            log.warn("Cannot decrypt crew contact for crewId={}: key or contact unavailable", crewId);
            return null;
        }
        try {
            byte[] payload = Base64.getDecoder().decode(encryptedValue.trim());
            if (payload.length < IV_LENGTH + TAG_LENGTH + 1) {
                log.warn("Cannot decrypt crew contact for crewId={}: payload too short", crewId);
                return null;
            }
            byte[] iv = Arrays.copyOfRange(payload, 0, IV_LENGTH);
            byte[] ciphertextAndTag = new byte[payload.length - IV_LENGTH];
            int ciphertextLength = payload.length - IV_LENGTH - TAG_LENGTH;
            System.arraycopy(payload, IV_LENGTH + TAG_LENGTH, ciphertextAndTag, 0, ciphertextLength);
            System.arraycopy(payload, IV_LENGTH, ciphertextAndTag, ciphertextLength, TAG_LENGTH);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, secretKey, new GCMParameterSpec(128, iv));
            return new String(cipher.doFinal(ciphertextAndTag), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException | GeneralSecurityException exception) {
            log.warn("Failed to decrypt crew contact for crewId={}", crewId);
            return null;
        }
    }
}
