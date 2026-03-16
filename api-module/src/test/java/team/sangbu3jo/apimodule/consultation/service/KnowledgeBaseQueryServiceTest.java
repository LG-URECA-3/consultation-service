package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.KnowledgeBase;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

@ExtendWith(MockitoExtension.class)
class KnowledgeBaseQueryServiceTest {

    @Mock
    private KnowledgeBaseRepository knowledgeBaseRepository;

    @InjectMocks
    private KnowledgeBaseQueryService knowledgeBaseQueryService;

    @Test
    void getTopFaqs_when_productLineCode_is_null_should_return_empty_list() {
        List<ConsultationContextCacheDto.FaqDto> result = knowledgeBaseQueryService.getTopFaqs(null);

        assertThat(result).isEmpty();
        verifyNoInteractions(knowledgeBaseRepository);
    }

    @Test
    void getTopFaqs_should_map_entities_to_faq_dto() {
        KnowledgeBase kb1 = KnowledgeBase.builder()
                .kbId(1L)
                .productLineCode(ProductLineCode.MOBILE)
                .request("유심 재설정 방법")
                .answer("설정 > 네트워크에서 재설정하세요.")
                .hitCount(10)
                .lastHitAt(Instant.now())
                .build();

        KnowledgeBase kb2 = KnowledgeBase.builder()
                .kbId(2L)
                .productLineCode(ProductLineCode.MOBILE)
                .request("데이터가 느려요")
                .answer("APN과 네트워크 상태를 확인하세요.")
                .hitCount(8)
                .lastHitAt(Instant.now())
                .build();

        when(knowledgeBaseRepository.findTop5ByProductLineCodeOrderByHitCountDesc(ProductLineCode.MOBILE))
                .thenReturn(List.of(kb1, kb2));

        List<ConsultationContextCacheDto.FaqDto> result =
                knowledgeBaseQueryService.getTopFaqs(ProductLineCode.MOBILE);

        assertThat(result).hasSize(2);

        assertThat(result.get(0).kbId()).isEqualTo(1L);
        assertThat(result.get(0).productLineCode()).isEqualTo("MOBILE");
        assertThat(result.get(0).request()).isEqualTo("유심 재설정 방법");
        assertThat(result.get(0).answer()).isEqualTo("설정 > 네트워크에서 재설정하세요.");

        assertThat(result.get(1).kbId()).isEqualTo(2L);
        assertThat(result.get(1).productLineCode()).isEqualTo("MOBILE");
        assertThat(result.get(1).request()).isEqualTo("데이터가 느려요");
        assertThat(result.get(1).answer()).isEqualTo("APN과 네트워크 상태를 확인하세요.");
    }
}