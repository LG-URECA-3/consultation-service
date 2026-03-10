package team.sangbu3jo.apimodule.outbox.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.coremodule.outbox.domain.OutboxEvent;
import team.sangbu3jo.coremodule.outbox.repository.OutboxEventRepository;

@Service
@RequiredArgsConstructor
public class OutboxStatusService {

    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    public void markPublished(Long outboxId) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(outboxId)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found. outboxId=" + outboxId));

        outboxEvent.markPublished();
        outboxEventRepository.save(outboxEvent);
    }

    @Transactional
    public void markFailed(Long outboxId, String errorMessage, int maxRetryCount) {
        OutboxEvent outboxEvent = outboxEventRepository.findById(outboxId)
                .orElseThrow(() -> new IllegalArgumentException("Outbox event not found. outboxId=" + outboxId));

        outboxEvent.markPublishFailed(errorMessage, maxRetryCount);
        outboxEventRepository.save(outboxEvent);
    }
}