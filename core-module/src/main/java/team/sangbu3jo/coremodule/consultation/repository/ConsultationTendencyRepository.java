package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationTendency;

import java.util.Optional;

public interface ConsultationTendencyRepository extends JpaRepository<ConsultationTendency, Long> {
    Optional<ConsultationTendency> findByConsultationId(Long consultationId);
}
