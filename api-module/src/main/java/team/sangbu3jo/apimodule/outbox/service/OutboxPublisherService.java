package team.sangbu3jo.apimodule.outbox.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.coremodule.outbox.domain.OutboxEvent;
import team.sangbu3jo.coremodule.outbox.domain.OutboxStatus;
import team.sangbu3jo.coremodule.outbox.repository.OutboxEventRepository;
import team.sangbu3jo.apimodule.kafka.service.KafkaProducerService;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboxPublisherService {

    private static final int MAX_RETRY_COUNT = 3;

    private final OutboxEventRepository outboxEventRepository;
    private final KafkaProducerService kafkaProducerService;
    private final OutboxTopicResolver outboxTopicResolver;

    @Transactional(readOnly = true)
    public List<OutboxEvent> findPendingEvents() {
        return outboxEventRepository.findTop100ByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);
    }

    public void publishPendingEvents() {
        List<OutboxEvent> pendingEvents = findPendingEvents();

        if (pendingEvents.isEmpty()) {
            return;
        }

        for (OutboxEvent event : pendingEvents) {
            publishSingleEvent(event);
        }
    }

    public void publishSingleEvent(OutboxEvent event) {
        String topic = outboxTopicResolver.resolve(event.getEventType());
        String key = String.valueOf(event.getAggregateId());
        String payload = event.getPayload();

        try {
            CompletableFuture<SendResult<String, String>> future =
                    kafkaProducerService.send(topic, key, payload);

            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    markPublished(event.getOutboxId());
                    log.info("Outbox 발행 성공 outboxId={}, topic={}, partition={}, offset={}",
                            event.getOutboxId(),
                            result.getRecordMetadata().topic(),
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                } else {
                    markFailed(event.getOutboxId(), ex.getMessage());
                    log.error("Outbox 발행 실패 outboxId={}, error={}",
                            event.getOutboxId(), ex.getMessage(), ex);
                }
            });

        } catch (Exception e) {
            markFailed(event.getOutboxId(), e.getMessage());
            log.error("Outbox 발행 예외 outboxId={}, error={}",
                    event.getOutboxId(), e.getMessage(), e);
        }
    }

    @Transactional
    public void markPublished(Long outboxId) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(outboxId)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found. outboxId=" + outboxId));

        outboxEvent.markPublished();
    }

    @Transactional
    public void markFailed(Long outboxId, String errorMessage) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(outboxId)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found. outboxId=" + outboxId));

        outboxEvent.markPublishFailed(errorMessage, MAX_RETRY_COUNT);
    }
}