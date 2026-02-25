package team.sangbu3jo.coremodule.consultation.domain;

/**
 * 상담 상태. DB consultations.status_code (ENUM: WAITING, IN_PROGRESS, DONE, CANCELED)
 */
public enum ConsultationStatus {
    WAITING,
    IN_PROGRESS,
    DONE,
    CANCELED
}