package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationEvent;

public interface ConsultationEventRepository extends JpaRepository<ConsultationEvent, Long> {
}
