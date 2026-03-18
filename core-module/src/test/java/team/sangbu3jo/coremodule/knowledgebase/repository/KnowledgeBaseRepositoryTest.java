package team.sangbu3jo.coremodule.knowledgebase.repository;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import team.sangbu3jo.coremodule.consultation.domain.KnowledgeBase;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;

@DataJpaTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.sql.init.mode=never",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class KnowledgeBaseRepositoryTest {

    @Autowired
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @Autowired
    private EntityManager em;

    @Test
    @DisplayName("incrementHitCount 호출 시 hit_count가 1 증가한다")
    void incrementHitCount_success() {
        // given
        KnowledgeBase kb = knowledgeBaseRepository.saveAndFlush(
                KnowledgeBase.builder()
                        .productLineCode(ProductLineCode.MOBILE)
                        .request("요금제 문의")
                        .answer("요금제 답변")
                        .hitCount(0)
                        .lastHitAt(null)
                        .build()
        );

        em.clear();

        // when
        int updated = knowledgeBaseRepository.incrementHitCount(kb.getKbId());

        em.flush();
        em.clear();

        // then
        KnowledgeBase updatedKb = knowledgeBaseRepository.findById(kb.getKbId()).orElseThrow();

        assertThat(updated).isEqualTo(1);
        assertThat(updatedKb.getHitCount()).isEqualTo(1);
    }
}