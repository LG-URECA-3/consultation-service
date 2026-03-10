package team.sangbu3jo.adminmodule.consultation.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@Getter
@AllArgsConstructor
public class AdminConsultationListRowDto {

    private Long consultationId;
    private Long customerId;
    private String customerName;
    private String consultationCategory;
    private String summaryText;
    private Long agentId;
    private ConsultationStatus statusCode;
    private Instant startedAt;
    private Instant endedAt;
    private Long parentConsultationId;
    private boolean recordExists;
}