package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;

import java.util.List;
import java.util.Optional;

public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {

    @Query("""
        select coalesce(max(m.messageSeq), 0)
          from ConsultationMessage m
         where m.consultationId = :consultationId
    """)
    int findMaxSeq(@Param("consultationId") Long consultationId);

    List<ConsultationMessage> findByConsultationIdOrderByMessageSeqAsc(Long consultationId);

    Optional<ConsultationMessage> findFirstByConsultationIdOrderByMessageSeqAsc(Long consultationId);
}