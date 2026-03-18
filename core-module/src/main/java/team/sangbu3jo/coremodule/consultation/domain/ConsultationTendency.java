package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "consultation_tendency")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ConsultationTendency {

    @Id
    @Column(name = "consultation_id")
    private Long consultationId;

    @Column(name = "customer_id")
    private Long customerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "price_sensitivity")
    private PriceSensitivity priceSensitivity;

    @Enumerated(EnumType.STRING)
    @Column(name = "decision_style")
    private DecisionStyle decisionStyle;

    @Enumerated(EnumType.STRING)
    @Column(name = "anxiety_level")
    private AnxietyLevel anxietyLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "sentiment_label")
    private SentimentLabel sentimentLabel;

    public enum PriceSensitivity { HIGH, MID, LOW }
    public enum DecisionStyle { CAUTIOUS, IMPULSIVE, INFO_SEEKING }
    public enum AnxietyLevel { HIGH, MID, LOW }
    public enum SentimentLabel { NEGATIVE, NEUTRAL, POSITIVE }
}
