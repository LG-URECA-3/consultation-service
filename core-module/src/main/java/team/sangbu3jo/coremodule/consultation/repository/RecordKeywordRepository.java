package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.RecordKeyword;

public interface RecordKeywordRepository extends JpaRepository<RecordKeyword, Long> {
    boolean existsByRecordIdAndKeywordId(Long recordId, Long keywordId);
}