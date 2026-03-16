package team.sangbu3jo.coremodule.customer.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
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
@Table(name = "customers")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "name", nullable = false)
    private String name;

    @Convert(converter = CustomerGradeConverter.class)
    @Column(name = "grade")
    private CustomerGrade grade;

    @Enumerated(EnumType.STRING)
    @Column(name = "gender")
    private CustomerGender gender;

    @Column(name = "age")
    private Integer age;

    @Column(name = "total_consult_count")
    private Integer totalConsultCount;

    @Column(name = "last_consulted_at")
    private Instant lastConsultedAt;

    @Column(name = "phone_hash", unique = true, nullable = false)
    private String phoneHash;

    @Column(name = "phone_cipher")
    private String phoneCipher;

    @Column(name = "phone_mask")
    private String phoneMask;

    @Column(name = "email_hash", unique = true)
    private String emailHash;

    @Column(name = "email_cipher")
    private String emailCipher;

    @Column(name = "email_mask")
    private String emailMask;

    @Column(name = "address_hash", unique = true, nullable = false)
    private String addressHash;

    @Column(name = "address_cipher")
    private String addressCipher;

    @Column(name = "address_mask")
    private String addressMask;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    /**
     * 상담 한 건을 반영해 누적 상담 횟수와 마지막 상담 시각을 갱신한다.
     */
    public void recordConsult(Instant consultedAt) {
        if (totalConsultCount == null) {
            totalConsultCount = 0;
        }
        totalConsultCount++;

        if (consultedAt != null) {
            if (lastConsultedAt == null || consultedAt.isAfter(lastConsultedAt)) {
                lastConsultedAt = consultedAt;
            }
        }
    }
}