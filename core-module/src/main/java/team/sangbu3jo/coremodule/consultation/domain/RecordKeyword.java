package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name = "record_keywords")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RecordKeyword {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // JPA 엔티티 구분을 위한 ID (스키마에 맞춰 복합키를 써도 되지만 대리키가 관리에 용이합니다)

    @Column(name = "record_id")
    private Long recordId;

    @Column(name = "keyword_id")
    private Long keywordId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_code")
    private SourceCode sourceCode;

    @Column(name = "weight")
    private Float weight;
}