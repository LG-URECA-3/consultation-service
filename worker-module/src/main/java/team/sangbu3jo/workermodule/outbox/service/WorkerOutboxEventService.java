package team.sangbu3jo.workermodule.outbox.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.sangbu3jo.coremodule.outbox.domain.OutboxEvent;
import team.sangbu3jo.coremodule.outbox.domain.OutboxEventType;
import team.sangbu3jo.coremodule.outbox.domain.OutboxStatus;
import team.sangbu3jo.coremodule.outbox.repository.OutboxEventRepository;

@Service
@RequiredArgsConstructor
public class WorkerOutboxEventService {

    private static final String CONSULTATION_AGGREGATE_TYPE = "CONSULTATION";

    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public void saveConsultationSummaryCompletedEvent(Long consultationId, Object payload) {
        try {
            String payloadJson = objectMapper.writeValueAsString(payload);

            OutboxEvent outboxEvent = OutboxEvent.builder()
                    .aggregateType(CONSULTATION_AGGREGATE_TYPE)
                    .aggregateId(consultationId)
                    .eventType(OutboxEventType.CONSULTATION_SUMMARY_COMPLETED)
                    .payload(payloadJson)
                    .status(OutboxStatus.PENDING)
                    .retryCount(0)
                    .build();

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Worker outbox payload 직렬화에 실패했습니다.", e);
        }
    }
}