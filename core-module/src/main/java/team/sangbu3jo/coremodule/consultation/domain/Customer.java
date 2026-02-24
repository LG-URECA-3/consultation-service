package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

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
}
