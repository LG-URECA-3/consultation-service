package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "consultations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "consultation_id")
    private Long consultationId;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "agent_id")
    private Long agentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "channel_code", nullable = false)
    private ChannelType channelCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_line_code", nullable = false)
    private ProductLineCode productLineCode;

    @Column(name = "issue_type_id")
    private Long issueTypeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_code", nullable = false)
    private ConsultationStatus statusCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "final_result_code")
    private ConsultationResult finalResultCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority_code")
    private Priority priorityCode;

    @Column(name = "parent_consultation_id")
    private Long parentConsultationId;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "view_count")
    private Integer viewCount;

    @Version
    @Column(name = "version")
    private Integer version;

    @Column(name = "created_at")
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    // 도메인 메서드 (선점용)

    public boolean isWaiting() {
        return this.statusCode == ConsultationStatus.WAITING;
    }

    public void markInProgress(Long agentId, Instant now) {
        this.agentId = agentId;
        this.statusCode = ConsultationStatus.IN_PROGRESS;
        this.startedAt = now;
    }

    public void end(ConsultationResult finalResultCode, Instant endedAt) {
        this.statusCode = ConsultationStatus.DONE;
        this.finalResultCode = finalResultCode;
        this.endedAt = endedAt;
    }
}