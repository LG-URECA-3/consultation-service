package team.sangbu3jo.apimodule.consultation.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationResult;

@Getter
@NoArgsConstructor
public class EndConsultationRequest {
    private ConsultationResult finalResultCode;
}