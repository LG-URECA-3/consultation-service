package team.sangbu3jo.apimodule.consultation.cache.dto;

import java.time.Instant;
import java.util.List;

public record ConsultationContextCacheDto(
        Long consultationId,
        CustomerDto customer,
        List<RecentConsultationDto> recentConsultations,
        CurrentConsultationDto currentConsultation,
        Instant warmedAt
) {
    public record CustomerDto(
            Long customerId,
            String name,
            String grade
    ) {}

    public record RecentConsultationDto(
            Long consultationId,
            String summaryText,
            Instant endedAt
    ) {}

    public record CurrentConsultationDto(
            Long consultationId,
            String statusCode,
            String channelCode,
            String productLineCode
    ) {}
}