package team.sangbu3jo.coremodule.consultation.repository;

import java.time.Instant;

import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

public interface AdminConsultationListRowView {

    Long getConsultationId();
    Long getCustomerId();
    String getCustomerName();
    String getConsultationCategory();
    String getSummaryText();
    Long getAgentId();
    ConsultationStatus getStatusCode();
    Instant getStartedAt();
    Instant getEndedAt();
    Long getParentConsultationId();
    Boolean getRecordExists();
}