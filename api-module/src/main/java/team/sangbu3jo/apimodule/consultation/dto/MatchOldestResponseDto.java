package team.sangbu3jo.apimodule.consultation.dto;

import java.time.Instant;
import java.util.Map;

public record MatchOldestResponseDto(
        Long consultationId,
        String customerName,
        String initialMessage,
        Map<String, Object> meta
) {
    public static MatchOldestResponseDto of(Long consultationId,
                                            String customerName,
                                            String initialMessage,
                                            Map<String, Object> meta) {
        return new MatchOldestResponseDto(
                consultationId,
                customerName,
                initialMessage,
                meta == null ? Map.of() : meta
        );
    }
}