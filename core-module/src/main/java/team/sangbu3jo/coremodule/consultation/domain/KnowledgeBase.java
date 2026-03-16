package team.sangbu3jo.coremodule.consultation.domain;

import java.time.Instant;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "knowledge_base")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class KnowledgeBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kb_id")
    private Long kbId;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_line_code")
    private ProductLineCode productLineCode;

    @Column(name = "request")
    private String request;

    @Column(name = "answer")
    private String answer;

    @Column(name = "hit_count")
    private Integer hitCount;

    @Column(name = "last_hit_at")
    private Instant lastHitAt;
}