package team.sangbu3jo.workermodule.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationCompletedEventPayload;
import team.sangbu3jo.workermodule.ai.service.ConsultationSummaryService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationCompletedConsumer {

    private final ObjectMapper objectMapper;
    private final ConsultationSummaryService consultationSummaryService;

    @KafkaListener(
            topics = "consultation.completed",
            groupId = "consultation-summary-worker"
    )
    public void consume(String message) {
        try {
            ConsultationCompletedEventPayload payload =
                    objectMapper.readValue(message, ConsultationCompletedEventPayload.class);

            Long consultationId = payload.consultationId();
            log.info("상담 완료 이벤트 수신 consultationId={}", consultationId);

            consultationSummaryService.processAndSaveSummary(consultationId);

            log.info("상담 요약 처리 완료 consultationId={}", consultationId);

        } catch (IllegalArgumentException e) {
            // 데이터 자체가 불완전한 경우: 재시도해도 소용없으므로 로그만 남기고 소비 종료
            log.error("재시도 불가 데이터 오류로 메시지를 스킵합니다. message={}", message, e);

        } catch (Exception e) {
            // 외부 API 장애, DB 일시 오류 등은 재시도 가치가 있음
            log.error("상담 완료 이벤트 처리 실패. message={}", message, e);
            throw new RuntimeException("Kafka consumer 처리 실패", e);
        }
    }
}