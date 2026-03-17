package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

class KnowledgeBaseCommandServiceTest {

    private ConsultationRepository consultationRepository;
    private KnowledgeBaseRepository knowledgeBaseRepository;
    private KnowledgeBaseCommandService knowledgeBaseCommandService;

    @BeforeEach
    void setUp() {
        consultationRepository = mock(ConsultationRepository.class);
        knowledgeBaseRepository = mock(KnowledgeBaseRepository.class);
        knowledgeBaseCommandService = new KnowledgeBaseCommandService(
                consultationRepository,
                knowledgeBaseRepository
        );
    }

    @Test
    @DisplayName("좋아요 받은 KB들의 hit_count 증가 요청을 처리한다")
    void increaseHitCounts_success() {
        Long consultationId = 1L;
        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L, 20L, 30L));

        when(consultationRepository.existsById(consultationId)).thenReturn(true);

        KnowledgeBaseFeedbackResponseDto response =
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request);

        assertThat(response.consultationId()).isEqualTo(consultationId);
        assertThat(response.updatedKbIds()).containsExactly(10L, 20L, 30L);
        assertThat(response.updatedCount()).isEqualTo(3);

        verify(knowledgeBaseRepository).incrementHitCount(10L);
        verify(knowledgeBaseRepository).incrementHitCount(20L);
        verify(knowledgeBaseRepository).incrementHitCount(30L);
    }

    @Test
    @DisplayName("중복된 kbId는 한 번만 증가 처리한다")
    void increaseHitCounts_deduplicate() {
        Long consultationId = 1L;
        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L, 10L, 20L));

        when(consultationRepository.existsById(consultationId)).thenReturn(true);

        KnowledgeBaseFeedbackResponseDto response =
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request);

        assertThat(response.updatedKbIds()).containsExactly(10L, 20L);
        assertThat(response.updatedCount()).isEqualTo(2);

        verify(knowledgeBaseRepository, times(1)).incrementHitCount(10L);
        verify(knowledgeBaseRepository, times(1)).incrementHitCount(20L);
    }

    @Test
    @DisplayName("존재하지 않는 상담이면 예외가 발생한다")
    void increaseHitCounts_consultationNotFound() {
        Long consultationId = 999L;
        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L));

        when(consultationRepository.existsById(consultationId)).thenReturn(false);

        assertThatThrownBy(() ->
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request)
        ).isInstanceOf(ApiException.class);

        verify(knowledgeBaseRepository, never()).incrementHitCount(anyLong());
    }
}