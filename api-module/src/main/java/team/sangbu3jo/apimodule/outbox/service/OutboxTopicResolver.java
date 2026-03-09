package team.sangbu3jo.apimodule.outbox.service;

import org.springframework.stereotype.Component;
import team.sangbu3jo.coremodule.outbox.domain.OutboxEventType;

@Component
public class OutboxTopicResolver {

    public String resolve(OutboxEventType eventType) {
        return switch (eventType) {
            case CONSULTATION_COMPLETED -> "consultation.completed";
            case CONSULTATION_SUMMARY_COMPLETED -> "consultation.summary.completed";
        };
    }
}