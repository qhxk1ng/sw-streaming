package com.smallworlds.util.crypto;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;

import static com.smallworlds.util.ConnectionConfiguration.WS_SECRET;

public class AES {

    private static final Logger log = LoggerFactory.getLogger(AES.class);

    private static final String ENCRYPTION_KEY = WS_SECRET;

    /**
     * Decrypts a message produced by the project's client-side CryptoJS usage.
     *
     * Behaviour:
     * - If the input appears to be plain JSON (starts with '{' or '[') return it unchanged.
     * - If Base64 decodes and starts with "Salted__" use OpenSSL/EVP_BytesToKey MD5 derivation (CryptoJS default when using a passphrase).
     * - Otherwise if decoded length >= 17 treat first 16 bytes as IV and remaining as ciphertext. Derive a 32-byte key from WS_SECRET via SHA-256.
     * - On any failure return the original input (do not throw) and log the problem.
     */
    public static String decrypt(String encryptedMessage) {
        if (encryptedMessage == null) {
            return null;
        }
        String trimmed = encryptedMessage.trim();
        // Quick check: looks like unencrypted JSON already
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            return encryptedMessage;
        }

        byte[] cipherData;
        try {
            cipherData = Base64.getDecoder().decode(trimmed);
        } catch (IllegalArgumentException e) {
            // Not valid base64 -> return original string
            log.debug("Input is not base64, returning original message");
            return encryptedMessage;
        }

        try {
            // OpenSSL salted format: "Salted__" + 8 bytes salt
            if (cipherData.length > 16) {
                String header = new String(cipherData, 0, Math.min(8, cipherData.length), StandardCharsets.UTF_8);
                if ("Salted__".equals(header)) {
                    // Salted format - derive key+iv using repeated MD5 (EVP_BytesToKey)
                    byte[] salt = Arrays.copyOfRange(cipherData, 8, 16);
                    byte[] encryptedBytes = Arrays.copyOfRange(cipherData, 16, cipherData.length);

                    byte[] pass = ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8);
                    byte[] keyIv = new byte[48]; // 32 (key) + 16 (iv)
                    MessageDigest md = MessageDigest.getInstance("MD5");
                    byte[] result = new byte[0];
                    int currentPos = 0;
                    while (currentPos < keyIv.length) {
                        md.reset();
                        md.update(result);
                        md.update(pass);
                        md.update(salt);
                        result = md.digest();
                        int copyLen = Math.min(result.length, keyIv.length - currentPos);
                        System.arraycopy(result, 0, keyIv, currentPos, copyLen);
                        currentPos += copyLen;
                    }

                    SecretKeySpec keySpec = new SecretKeySpec(Arrays.copyOfRange(keyIv, 0, 32), "AES");
                    IvParameterSpec ivSpec = new IvParameterSpec(Arrays.copyOfRange(keyIv, 32, 48));

                    Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                    cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
                    byte[] decrypted = cipher.doFinal(encryptedBytes);
                    return new String(decrypted, StandardCharsets.UTF_8);
                }
            }

            // Otherwise assume format: IV (16 bytes) + ciphertext
            if (cipherData.length > 16) {
                byte[] iv = Arrays.copyOfRange(cipherData, 0, 16);
                byte[] encryptedBytes = Arrays.copyOfRange(cipherData, 16, cipherData.length);

                // Derive a 256-bit key from the passphrase using SHA-256
                MessageDigest sha = MessageDigest.getInstance("SHA-256");
                byte[] keyBytes = sha.digest(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8));

                SecretKeySpec keySpec = new SecretKeySpec(keyBytes, "AES");
                IvParameterSpec ivSpec = new IvParameterSpec(iv);

                Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
                cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);

                byte[] decrypted = cipher.doFinal(encryptedBytes);
                return new String(decrypted, StandardCharsets.UTF_8);
            }

            // Not enough data to decrypt; return original
            log.debug("Decoded data is not in a recognized encrypted format (too short)");
            return encryptedMessage;
        } catch (BadPaddingException e) {
            log.warn("Bad padding during AES decrypt (wrong key/iv or malformed ciphertext)", e);
            return null; // caller can decide how to treat null
        } catch (Exception e) {
            log.error("Error during AES decrypt", e);
            return null;
        }
    }

    public static String encrypt(String decryptedMessage) {
        // leave existing encrypt implementation as-is (kept for completeness)
        try {
            // Generate random salt
            byte[] salt = new byte[8];
            for (int i = 0; i < 8; i++) {
                salt[i] = (byte) (Math.random() * 255);
            }

            // Derive key & IV with repeated MD5 (CryptoJS default for passphrase/OpenSSL)
            byte[] pass = ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8);
            byte[] keyIv = new byte[48];
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] result = null;
            int currentPos = 0;

            while (currentPos < 48) {
                md.update(result == null ? new byte[0] : result);
                md.update(pass);
                md.update(salt);
                result = md.digest();
                System.arraycopy(result, 0, keyIv, currentPos, result.length);
                currentPos += result.length;
            }

            // First 32 bytes = key, next 16 = IV
            SecretKeySpec keySpec = new SecretKeySpec(Arrays.copyOfRange(keyIv, 0, 32), "AES");
            IvParameterSpec ivSpec = new IvParameterSpec(Arrays.copyOfRange(keyIv, 32, 48));

            // Encrypt with AES/CBC/PKCS5
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
            byte[] encrypted = cipher.doFinal(decryptedMessage.getBytes(StandardCharsets.UTF_8));

            // Prepend "Salted__" (8 bytes), next 8 bytes are the salt
            byte[] saltedEncrypted = new byte[8 + salt.length + encrypted.length];
            System.arraycopy("Salted__".getBytes(StandardCharsets.UTF_8), 0, saltedEncrypted, 0, 8);
            System.arraycopy(salt, 0, saltedEncrypted, 8, salt.length);
            System.arraycopy(encrypted, 0, saltedEncrypted, 8 + salt.length, encrypted.length);

            return Base64.getEncoder().encodeToString(saltedEncrypted);

        } catch (Exception e) {
            log.error("Error during AES encrypt", e);
            return null;
        }
    }
}