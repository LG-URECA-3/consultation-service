package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;

public interface ConsultationRecordRepository extends JpaRepository<ConsultationRecord, Long> {
}
