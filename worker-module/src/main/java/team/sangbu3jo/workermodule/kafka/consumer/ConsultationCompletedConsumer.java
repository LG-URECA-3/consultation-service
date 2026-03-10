package team.sangbu3jo.workermodule.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationCompletedEventPayload;
import team.sangbu3jo.workermodule.ai.exception.AiProcessingException;
import team.sangbu3jo.workermodule.ai.exception.AiQuotaExceededException;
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
            log.error("재시도 불가 데이터 오류로 메시지를 스킵합니다. message={}", message, e);

        } catch (AiQuotaExceededException e) {
            log.error("Gemini quota 초과로 메시지를 스킵합니다. message={}", message, e);

        } catch (AiProcessingException e) {
            log.error("AI 처리 실패로 재시도 대상입니다. message={}", message, e);
            throw e;

        } catch (Exception e) {
            log.error("상담 완료 이벤트 처리 실패. message={}", message, e);
            throw new RuntimeException("Kafka consumer 처리 실패", e);
        }
    }
}