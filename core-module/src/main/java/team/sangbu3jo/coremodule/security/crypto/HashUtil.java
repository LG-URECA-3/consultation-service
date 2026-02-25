package team.sangbu3jo.coremodule.security.crypto;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * 개인정보 검색/UNIQUE 처리를 위한 단방향 해시 유틸.
 * <p>
 * - SHA-256: 단방향, 복호화 불가, DB 검색·인덱스용 고정 길이 해시
 * - HMAC-SHA256: 시크릿 키 사용으로 추측공격·레인보우 테이블 방어, 검색/UNIQUE 유지
 */
public final class HashUtil {

    private HashUtil() {
    }

    /**
     * SHA-256 해시 생성 (64자리 hex)
     *
     * @param value 해시 대상 (전화번호, 주소 등)
     * @return 64자리 hex 문자열
     */
    public static String sha256(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Hash value must not be null or blank");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /**
     * HMAC-SHA256 해시 생성 (검색/UNIQUE 유지 + 추측공격 방어)
     *
     * @param value  해시 대상 (전화번호, 주소 등)
     * @param secret 서버 비밀키 (app.crypto.hash-secret). 외부(.env)로 관리
     * @return 64자리 hex 문자열
     */
    public static String hmacSha256(String value, String secret) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Hash value must not be null or blank");
        }
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("HMAC secret must not be null or blank");
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            mac.init(keySpec);
            byte[] out = mac.doFinal(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(out);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("HMAC-SHA256 failed", e);
        }
    }
}
