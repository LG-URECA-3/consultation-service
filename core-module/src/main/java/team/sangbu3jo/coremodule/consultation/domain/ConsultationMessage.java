package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "consultation_messages")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ConsultationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "message_id")
    private Long messageId;

<<<<<<< HEAD
    @Column(name = "consultation_id", nullable = false)
    private Long consultationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type", nullable = false)
    private SenderType senderType;

    @Lob
    @Column(name = "content", nullable = false)
=======
    @Column(name = "consultation_id")
    private Long consultationId;

    @Enumerated(EnumType.STRING)
    @Column(name = "sender_type")
    private SenderType senderType;

    @Column(name = "content", nullable = false, columnDefinition = "text")
>>>>>>> develop
    private String content;

    @Column(name = "message_seq")
    private Integer messageSeq;

    @Column(name = "sent_at")
    private Instant sentAt;
<<<<<<< HEAD
}
=======
}
>>>>>>> develop
