package team.sangbu3jo.coremodule.outbox.dto;

import java.time.Instant;

public record ConsultationSummaryCompletedEventPayload(
        Long consultationId,
        Long recordId,
        Instant completedAt
) {
}