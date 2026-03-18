package team.sangbu3jo.apimodule.consultation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class SendConsultationMessageResponseDto {
    private Long consultationId;
    private Long messageId;
    private String senderType;
    private String content;
    private Integer messageSeq;
    private Instant sentAt;
}
