package team.sangbu3jo.coremodule.consultation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import team.sangbu3jo.coremodule.consultation.domain.Keyword;
import java.util.Optional;

public interface KeywordRepository extends JpaRepository<Keyword, Long> {
    Optional<Keyword> findByKeywordName(String keywordName);
}