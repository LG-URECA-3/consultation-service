package team.sangbu3jo.apimodule.consultation.dto;

import java.time.Instant;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class WaitingConsultationResponseDto {
    private Long consultationId;
    private Long customerId;
    private Long agentId;
    private String channelCode;
    private String productLineCode;
    private String statusCode;
    private String priorityCode;
    private Instant createdAt;
}