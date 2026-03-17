package team.sangbu3jo.coremodule.knowledgebase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.domain.KnowledgeBase;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {

    List<KnowledgeBase> findTop5ByProductLineCodeOrderByHitCountDesc(ProductLineCode productLineCode);
    
    @Modifying
    @Query("""
        UPDATE KnowledgeBase kb
        SET kb.hitCount = kb.hitCount + 1
        WHERE kb.kbId = :kbId
    """)
    int incrementHitCount(@Param("kbId") Long kbId);
}