package team.sangbu3jo.apimodule.consultation.api;

import lombok.Getter;
import lombok.NoArgsConstructor;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationCategory;
import team.sangbu3jo.coremodule.consultation.domain.Priority;

@Getter
@NoArgsConstructor
public class CreateConsultationRequestDto {

    private Long customerId;
    private ChannelType channel;               // CALL/CHAT/...
    private ConsultationCategory category;     // BILLING/...
    private Long issueTypeId;                  // optional
    private Priority priority;                 // optional (default MID)
    private String initialMessage;             // optional
}