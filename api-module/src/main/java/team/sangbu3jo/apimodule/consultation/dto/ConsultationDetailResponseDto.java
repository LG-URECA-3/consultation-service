package team.sangbu3jo.apimodule.consultation.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;

import java.time.Instant;
import java.util.List;

@Getter
@Builder
@AllArgsConstructor
public class ConsultationDetailResponseDto {

    private Long consultationId;

    private Long customerId;
    private Long agentId;

    private ChannelType channelCode;
    private ProductLineCode productLineCode;
    private ConsultationStatus statusCode;

    private Instant startedAt;
    private Instant endedAt;

    // 상담 레코드(요약)
    private String summaryText;
    private String customerRequest;
    private String agentAction;

    // 상담 원문(메시지)
    private List<MessageDto> messages;

    // 상태값(summary/embedding)
    private String summaryStatus;     // "DONE" or "PENDING"
    private String embeddingStatus;   // 일단 null

    @Getter
    @AllArgsConstructor
    public static class MessageDto {
        private String senderType;
        private String content;
        private Integer messageSeq;
        private Instant sentAt;
    }
}