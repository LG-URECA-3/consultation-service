package team.sangbu3jo.apimodule.consultation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class AssignResponseDto {

    private Long consultationId;
    private String status;     // IN_PROGRESS
    private Long agentId;
    private Instant startedAt;
    private Integer version;

    public static AssignResponseDto from(Consultation c) {
        return new AssignResponseDto(
                c.getConsultationId(),
                c.getStatusCode().name(),
                c.getAgentId(),
                c.getStartedAt(),
                c.getVersion()
        );
    }
}