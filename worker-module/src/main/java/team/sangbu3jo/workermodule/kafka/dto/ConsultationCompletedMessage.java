package team.sangbu3jo.workermodule.kafka.dto;

import java.time.Instant;

public record ConsultationCompletedMessage(
        Long consultationId,
        Long customerId,
        Long agentId,
        String channelCode,
        String productLineCode,
        Long issueTypeId,
        Instant endedAt
) {
}