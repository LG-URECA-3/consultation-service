package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "issue_types")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class IssueType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "issue_type_id")
    private Long issueTypeId;

    @Enumerated(EnumType.STRING)
    @Column(name = "category_code", nullable = false)
    private IssueCategory categoryCode;

    @Column(name = "issue_type_name", nullable = false)
    private String issueTypeName;

    @Column(name = "is_active")
    private Boolean isActive;

    @Column(name = "created_at")
    private Instant createdAt;
}
