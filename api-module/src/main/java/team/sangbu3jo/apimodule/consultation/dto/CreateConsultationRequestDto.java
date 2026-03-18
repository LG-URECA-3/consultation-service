package team.sangbu3jo.apimodule.consultation.dto;

import lombok.Getter;
import lombok.NoArgsConstructor;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;

@Getter
@NoArgsConstructor
public class CreateConsultationRequestDto {
    private String customerName;
    private String phone;

    private ChannelType channel;
    private ProductLineCode productLineCode;
    private Long issueTypeId;
    private Priority priority;
    private String initialMessage;
    private String faqSessionId;
}