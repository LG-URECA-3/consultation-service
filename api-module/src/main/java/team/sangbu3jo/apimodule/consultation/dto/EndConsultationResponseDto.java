package team.sangbu3jo.apimodule.consultation.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EndConsultationResponseDto {
    private Long consultationId;
    private String statusCode;
    private String finalResultCode;
    private Instant endedAt;
    private long todayDoneCount;
}