package team.sangbu3jo.apimodule.consultation.event;

import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import team.sangbu3jo.apimodule.consultation.service.ConsultationWorkflowService;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsultationCreatedEventListener {

    private final ConsultationWorkflowService consultationWorkflowService;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handle(ConsultationCreatedEvent event) {
        log.info("Consultation created after commit. consultationId={}, customerId={}",
                event.consultationId(), event.customerId());

        consultationWorkflowService.handleCreated(
                event.consultationId(),
                event.customerId(),
                event.faqSessionId()
        );
    }
}