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
    private String consultationCategory;
    private String summaryText;
    private Long agentId;
    private ConsultationStatus statusCode;
    private Instant startedAt;
    private Instant endedAt;
}