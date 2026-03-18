package team.sangbu3jo.apimodule.consultation.event;

public record ConsultationCreatedEvent(
        Long consultationId,
        Long customerId,
        String faqSessionId
) {
}