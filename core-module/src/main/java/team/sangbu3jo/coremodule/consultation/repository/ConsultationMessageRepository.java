package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;

import java.util.List;

public interface ConsultationMessageRepository extends JpaRepository<ConsultationMessage, Long> {

    // 상담 ID로 메시지 목록을 조회하고 메시지 순서(messageSeq)대로 오름차순 정렬
    List<ConsultationMessage> findByConsultationIdOrderByMessageSeqAsc(Long consultationId);
}