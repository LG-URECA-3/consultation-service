package team.sangbu3jo.workermodule.kafka.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationCompletedEventPayload;
import team.sangbu3jo.workermodule.ai.exception.AiProcessingException;
import team.sangbu3jo.workermodule.ai.exception.AiQuotaExceededException;
import team.sangbu3jo.workermodule.ai.service.ConsultationAiProcessingWorkerService;
import team.sangbu3jo.workermodule.ai.service.ConsultationSummaryService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationCompletedConsumer {

    private final ObjectMapper objectMapper;
    private final ConsultationSummaryService consultationSummaryService;
    private final ConsultationAiProcessingWorkerService consultationAiProcessingWorkerService;

    @KafkaListener(
            topics = "consultation.completed",
            groupId = "consultation-summary-worker"
    )
    public void consume(String message) {
        Long consultationId = null;

        try {
            ConsultationCompletedEventPayload payload =
                    objectMapper.readValue(message, ConsultationCompletedEventPayload.class);

            consultationId = payload.consultationId();
            log.info("상담 완료 이벤트 수신 consultationId={}", consultationId);

            if (consultationAiProcessingWorkerService.isCompleted(consultationId)) {
                log.info("이미 COMPLETED 상태인 상담입니다. 재처리를 건너뜁니다. consultationId={}", consultationId);
                return;
            }

            consultationAiProcessingWorkerService.markProcessing(consultationId);

            consultationSummaryService.processAndSaveSummary(consultationId);

            consultationAiProcessingWorkerService.markCompleted(consultationId);

            log.info("상담 요약 처리 완료 consultationId={}", consultationId);

        } catch (IllegalArgumentException e) {
            log.error("재시도 불가 데이터 오류로 메시지를 스킵합니다. message={}", message, e);
            if (consultationId != null) {
                consultationAiProcessingWorkerService.markFailed(consultationId, e.getMessage());
            }

        } catch (AiQuotaExceededException e) {
            log.error("Gemini quota 초과로 메시지를 스킵합니다. message={}", message, e);
            if (consultationId != null) {
                consultationAiProcessingWorkerService.markFailed(consultationId, e.getMessage());
            }

        } catch (AiProcessingException e) {
            log.error("AI 처리 실패로 재시도 대상입니다. message={}", message, e);
            if (consultationId != null) {
                consultationAiProcessingWorkerService.markFailed(consultationId, e.getMessage());
            }
            throw e;

        } catch (Exception e) {
            log.error("상담 완료 이벤트 처리 실패. message={}", message, e);
            if (consultationId != null) {
                consultationAiProcessingWorkerService.markFailed(consultationId, e.getMessage());
            }
            throw new RuntimeException("Kafka consumer 처리 실패", e);
        }
    }
}