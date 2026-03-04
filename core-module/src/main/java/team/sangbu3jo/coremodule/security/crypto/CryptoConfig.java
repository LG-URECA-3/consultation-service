package team.sangbu3jo.coremodule.security.crypto;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AES 암호화용 SecretKey 빈.
 * <p>
 * - app.crypto.aes-secret 가 설정된 경우에만 빈 생성 (32글자 문자열 또는 Base64 인코딩 32바이트)
 * - 미설정 시 빈 없음 → 시드에서 cipher 는 null 로 저장
 */
@Configuration
public class CryptoConfig {

    private static final String AES = "AES";
    private static final int AES_256_KEY_BYTES = 32;

    @Bean
    @ConditionalOnProperty(name = "app.crypto.aes-secret")
    public SecretKey aesSecretKey(@Value("${app.crypto.aes-secret}") String aesSecret) {
        if (aesSecret == null || aesSecret.isBlank()) {
            throw new IllegalStateException("app.crypto.aes-secret must not be blank when set");
        }
        byte[] keyBytes;
        String trimmed = aesSecret.trim();
        if (trimmed.getBytes(StandardCharsets.UTF_8).length == AES_256_KEY_BYTES) {
            keyBytes = trimmed.getBytes(StandardCharsets.UTF_8);
        } else {
            keyBytes = Base64.getDecoder().decode(trimmed);
        }
        if (keyBytes.length != AES_256_KEY_BYTES) {
            throw new IllegalStateException(
                    "AES key must be 32 bytes (got " + keyBytes.length + "). Use 32-char string or Base64 of 32 bytes.");
        }
        return new SecretKeySpec(keyBytes, AES);
    }
}
