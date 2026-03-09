package team.sangbu3jo.coremodule.outbox.dto;

import java.time.Instant;

public record ConsultationCompletedEventPayload(
        Long consultationId,
        Long customerId,
        Long agentId,
        String channelCode,
        String productLineCode,
        Long issueTypeId,
        Instant endedAt
) {
}