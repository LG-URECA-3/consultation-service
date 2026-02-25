package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;

public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {
}
