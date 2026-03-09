package team.sangbu3jo.apimodule.consultation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class CreateConsultationResponseDto {
    private Long consultationId;
    private String status;
    private Instant createdAt;
}