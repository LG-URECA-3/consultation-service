package team.sangbu3jo.apimodule.consultation.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;

@Getter
@NoArgsConstructor
public class SendConsultationMessageRequest {
    private String content;
    private SenderType senderType;
}
