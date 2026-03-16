package team.sangbu3jo.coremodule.knowledgebase.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.domain.KnowledgeBase;

public interface KnowledgeBaseRepository extends JpaRepository<KnowledgeBase, Long> {

    List<KnowledgeBase> findTop5ByProductLineCodeOrderByHitCountDesc(ProductLineCode productLineCode);
}