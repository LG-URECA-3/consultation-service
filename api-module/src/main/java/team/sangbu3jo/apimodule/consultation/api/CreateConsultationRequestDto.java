package team.sangbu3jo.apimodule.consultation.api;

import lombok.Getter;
import lombok.NoArgsConstructor;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationCategory;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;

@Getter
@NoArgsConstructor
public class CreateConsultationRequestDto {

    private Long customerId;
    private ChannelType channel;               // CALL/CHAT/...
    private ProductLineCode productLineCode;     // BILLING/...
    private Long issueTypeId;                  // optional
    private Priority priority;                 // optional (default MID)
    private String initialMessage;             // optional
}