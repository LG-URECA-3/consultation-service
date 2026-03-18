package team.sangbu3jo.apimodule.consultation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;

import java.time.Instant;

@Getter
@Builder
@AllArgsConstructor
public class ConsultationListResponseDto {

    private Long consultationId;
    private Long customerId;
    private String customerName;
    private Long agentId;

    private ChannelType channelCode;
    private ProductLineCode productLineCode;
    private ConsultationStatus statusCode;

    // 목록에서는 요약 또는 첫 메시지 보여주기
    private String summaryText;
    private String firstMessage;

    // startedAt 기준으로 기간 조회하니 그대로 내려줌
    private Instant startedAt;
    private Instant endedAt;

     // 상태값(summary/embedding) 포함 요구사항 처리용
     // DB에 embedding 상태 컬럼/테이블이 없어서 지금은 "summary 유무"만 확정적으로 제공
     // embeddingStatus는 추후 ES 인덱싱 상태 테이블/컬럼 생기면 연결
    private String summaryStatus;     // "DONE" or "PENDING"
    private String embeddingStatus;   // 일단 null
}