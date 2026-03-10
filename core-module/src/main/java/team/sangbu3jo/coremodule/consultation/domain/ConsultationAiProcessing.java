package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "consultation_ai_processing")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ConsultationAiProcessing {

    @Id
    @Column(name = "consultation_id")
    private Long consultationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "processing_status", nullable = false, length = 20)
    private AiProcessingStatus processingStatus;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "last_error", columnDefinition = "text")
    private String lastError;

    @Column(name = "requested_at")
    private Instant requestedAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();

        if (this.processingStatus == null) {
            this.processingStatus = AiProcessingStatus.PENDING;
        }
        if (this.retryCount == null) {
            this.retryCount = 0;
        }
        if (this.requestedAt == null) {
            this.requestedAt = now;
        }
        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
    }

    public void markPending() {
        this.processingStatus = AiProcessingStatus.PENDING;
        this.updatedAt = Instant.now();
    }

    public void markProcessing() {
        this.processingStatus = AiProcessingStatus.PROCESSING;
        this.startedAt = Instant.now();
        this.updatedAt = Instant.now();
        this.lastError = null;
    }

    public void markCompleted() {
        this.processingStatus = AiProcessingStatus.COMPLETED;
        this.completedAt = Instant.now();
        this.updatedAt = Instant.now();
        this.lastError = null;
    }

    public void markFailed(String errorMessage) {
        this.processingStatus = AiProcessingStatus.FAILED;
        this.retryCount = this.retryCount + 1;
        this.lastError = errorMessage;
        this.updatedAt = Instant.now();
    }

    public boolean isCompleted() {
        return this.processingStatus == AiProcessingStatus.COMPLETED;
    }
}