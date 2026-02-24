package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

import java.time.Instant;

public interface ConsultationRepository extends JpaRepository<Consultation, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Consultation c
           set c.agentId = :agentId,
               c.statusCode = :inProgress,
               c.startedAt = :now
         where c.consultationId = :consultationId
           and c.statusCode = :waiting
    """)
    int assignIfWaiting(@Param("consultationId") Long consultationId,
                        @Param("agentId") Long agentId,
                        @Param("now") Instant now,
                        @Param("waiting") ConsultationStatus waiting,
                        @Param("inProgress") ConsultationStatus inProgress);
}