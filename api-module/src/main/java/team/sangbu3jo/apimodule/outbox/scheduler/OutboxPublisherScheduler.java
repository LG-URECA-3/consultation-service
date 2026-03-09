package team.sangbu3jo.apimodule.outbox.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import team.sangbu3jo.apimodule.outbox.service.OutboxPublisherService;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxPublisherScheduler {

    private final OutboxPublisherService outboxPublisherService;

    @Scheduled(fixedDelay = 3000)
    public void publishPendingOutboxEvents() {
        outboxPublisherService.publishPendingEvents();
    }
}