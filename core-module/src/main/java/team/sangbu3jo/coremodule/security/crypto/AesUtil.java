package team.sangbu3jo.coremodule.security.crypto;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * AES-256-GCM 방식으로 개인정보(DB 컬럼)를 암·복호화하는 공통 유틸.
 * <p>
 * - 비즈니스 로직이 암호화를 직접 다루지 않도록 분리
 * - JPA AttributeConverter 또는 시드 등에서만 사용
 * <p>
 * - AES-256-GCM (기밀성 + 무결성), 암호화 시마다 랜덤 IV, IV+암호문을 Base64로 저장
 */
public final class AesUtil {

    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int IV_LENGTH = 12;
    private static final int TAG_LENGTH_BIT = 128;

    private AesUtil() {
    }

    /**
     * 평문을 AES-256-GCM으로 암호화한다.
     *
     * @param plainText 암호화할 평문 (예: 전화번호, 주소)
     * @param secretKey AES 비밀키 (32바이트)
     * @return Base64 인코딩된 암호문 (IV + CipherText + AuthTag)
     */
    public static String encrypt(String plainText, SecretKey secretKey) {
        if (plainText == null) return null;
        try {
            byte[] iv = generateIv();
            GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, gcmSpec);
            byte[] encrypted = cipher.doFinal(plainText.getBytes(java.nio.charset.StandardCharsets.UTF_8));

            byte[] ivAndCipherText = new byte[iv.length + encrypted.length];
            System.arraycopy(iv, 0, ivAndCipherText, 0, iv.length);
            System.arraycopy(encrypted, 0, ivAndCipherText, iv.length, encrypted.length);

            return Base64.getEncoder().encodeToString(ivAndCipherText);
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM encryption failed", e);
        }
    }

    /**
     * AES-256-GCM 암호문을 복호화한다.
     *
     * @param cipherText Base64 암호문
     * @param secretKey  AES 비밀키
     * @return 복호화된 평문 (위변조 시 예외)
     */
    public static String decrypt(String cipherText, SecretKey secretKey) {
        if (cipherText == null || cipherText.isBlank()) return null;
        try {
            byte[] decoded = Base64.getDecoder().decode(cipherText);
            byte[] iv = new byte[IV_LENGTH];
            byte[] encrypted = new byte[decoded.length - IV_LENGTH];
            System.arraycopy(decoded, 0, iv, 0, IV_LENGTH);
            System.arraycopy(decoded, IV_LENGTH, encrypted, 0, encrypted.length);

            GCMParameterSpec gcmSpec = new GCMParameterSpec(TAG_LENGTH_BIT, iv);
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, secretKey, gcmSpec);
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("AES-GCM decryption failed", e);
        }
    }

    private static byte[] generateIv() {
        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }
}
