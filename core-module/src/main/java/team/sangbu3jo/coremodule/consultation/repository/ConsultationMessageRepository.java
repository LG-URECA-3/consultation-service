<<<<<<< HEAD:core-module/src/main/java/team/sangbu3jo/coremodule/consultation/infra/ConsultationMessageRepository.java
package team.sangbu3jo.coremodule.consultation.infra;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;

public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {

    @Query(
        """
            select coalesce(max(m.messageSeq), 0)
            from ConsultationMessage m
            where m.consultationId = :consultationId
        """
        )
    int findMaxSeq(@Param("consultationId") Long consultationId);
}
=======
package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;

public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {
}
>>>>>>> develop:core-module/src/main/java/team/sangbu3jo/coremodule/consultation/repository/ConsultationMessageRepository.java
