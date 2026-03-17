package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

class KnowledgeBaseCommandServiceTest {

    private ConsultationRepository consultationRepository;
    private KnowledgeBaseRepository knowledgeBaseRepository;
    private ConsultationCacheService consultationCacheService;

    private KnowledgeBaseCommandService knowledgeBaseCommandService;

    @BeforeEach
    void setUp() {
        consultationRepository = mock(ConsultationRepository.class);
        knowledgeBaseRepository = mock(KnowledgeBaseRepository.class);
        consultationCacheService = mock(ConsultationCacheService.class);

        knowledgeBaseCommandService = new KnowledgeBaseCommandService(
                consultationRepository,
                knowledgeBaseRepository,
                consultationCacheService
        );
    }

    @Test
    @DisplayName("좋아요 받은 KB들의 hit_count를 증가시키고 캐시를 재워밍한다")
    void increaseHitCounts_success() {
        // given
        Long consultationId = 1L;
        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(100L)
                .agentId(null)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(null)
                .statusCode(ConsultationStatus.WAITING)
                .finalResultCode(null)
                .priorityCode(Priority.MID)
                .parentConsultationId(null)
                .startedAt(null)
                .endedAt(null)
                .viewCount(0)
                .build();

        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L, 20L, 30L));

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));

        // when
        KnowledgeBaseFeedbackResponseDto response =
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request);

        // then
        assertThat(response.consultationId()).isEqualTo(consultationId);
        assertThat(response.updatedKbIds()).containsExactly(10L, 20L, 30L);
        assertThat(response.updatedCount()).isEqualTo(3);

        verify(knowledgeBaseRepository).incrementHitCount(10L);
        verify(knowledgeBaseRepository).incrementHitCount(20L);
        verify(knowledgeBaseRepository).incrementHitCount(30L);

        verify(consultationCacheService).warmUpConsultationContext(consultationId, 100L);
    }

    @Test
    @DisplayName("중복된 kbId는 한 번만 증가시키고 캐시도 한 번 재워밍한다")
    void increaseHitCounts_deduplicate() {
        // given
        Long consultationId = 1L;
        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(200L)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.WAITING)
                .priorityCode(Priority.MID)
                .viewCount(0)
                .build();

        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L, 10L, 20L, 20L));

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));

        // when
        KnowledgeBaseFeedbackResponseDto response =
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request);

        // then
        assertThat(response.updatedKbIds()).containsExactly(10L, 20L);
        assertThat(response.updatedCount()).isEqualTo(2);

        verify(knowledgeBaseRepository, times(1)).incrementHitCount(10L);
        verify(knowledgeBaseRepository, times(1)).incrementHitCount(20L);
        verify(consultationCacheService, times(1))
                .warmUpConsultationContext(consultationId, 200L);
    }

    @Test
    @DisplayName("상담이 없으면 예외가 발생하고 hit_count와 캐시 재워밍은 수행되지 않는다")
    void increaseHitCounts_consultationNotFound() {
        // given
        Long consultationId = 999L;
        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of(10L));

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() ->
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request)
        ).isInstanceOf(ApiException.class);

        verify(knowledgeBaseRepository, never()).incrementHitCount(anyLong());
        verify(consultationCacheService, never()).warmUpConsultationContext(anyLong(), anyLong());
    }

    @Test
    @DisplayName("요청 kbIds가 비어 있으면 예외가 발생한다")
    void increaseHitCounts_invalidRequest_emptyKbIds() {
        // given
        Long consultationId = 1L;
        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(100L)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.WAITING)
                .priorityCode(Priority.MID)
                .viewCount(0)
                .build();

        KnowledgeBaseFeedbackRequestDto request =
                new KnowledgeBaseFeedbackRequestDto(List.of());

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));

        // when & then
        assertThatThrownBy(() ->
                knowledgeBaseCommandService.increaseHitCounts(consultationId, request)
        ).isInstanceOf(ApiException.class);

        verify(knowledgeBaseRepository, never()).incrementHitCount(anyLong());
        verify(consultationCacheService, never()).warmUpConsultationContext(anyLong(), anyLong());
    }
}