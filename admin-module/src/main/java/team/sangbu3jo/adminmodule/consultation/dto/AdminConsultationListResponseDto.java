package team.sangbu3jo.adminmodule.consultation.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@Getter
@Builder
@AllArgsConstructor
public class AdminConsultationListResponseDto {

    private Long consultationId;
    private String customerName;
    private String consultationCategory; // 우선 productLineCode 기준으로 내려줌
    private String summaryText;
    private Long agentId;
    private ConsultationStatus statusCode;
    private Instant startedAt;
    private Instant endedAt;
}