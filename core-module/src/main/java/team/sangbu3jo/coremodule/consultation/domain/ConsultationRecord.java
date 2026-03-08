package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;

@Entity
@Table(name = "consultation_records")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ConsultationRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "record_id")
    private Long recordId;

    @Column(name = "consultation_id", unique = true)
    private Long consultationId;

    @Column(name = "summary_text", nullable = false, columnDefinition = "text")
    private String summaryText;

    public void updateSummaryText(String summaryText) {
        this.summaryText = summaryText;
    }

    // 필요한 다른 필드들 (customerRequest, agentAction 등) 추가
}
