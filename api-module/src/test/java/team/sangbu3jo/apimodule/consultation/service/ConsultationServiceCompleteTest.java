package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import team.sangbu3jo.apimodule.consultation.dto.EndConsultationResponseDto;
import team.sangbu3jo.apimodule.outbox.service.OutboxEventService;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceCompleteTest {

    @Mock ConsultationRepository consultationRepository;
    @Mock ConsultationMessageRepository consultationMessageRepository;
    @Mock ConsultationRecordRepository consultationRecordRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock ConsultationQueueService consultationQueueService;
    @Mock ConsultationCacheService consultationCacheService;
    @Mock OutboxEventService outboxEventService;
    @Mock ConsultationAiProcessingService consultationAiProcessingService;
    @Mock DailyDoneCounterService dailyDoneCounterService;

    @InjectMocks ConsultationService consultationService;

    @Test
    void complete_when_in_progress_should_increment_today_counter() {
        // given
        Long consultationId = 10L;
        Long loginUserId = 100L;
        Instant endedAt = Instant.parse("2026-03-10T10:00:00Z");

        Consultation inProgress = Consultation.builder()
                .consultationId(consultationId)
                .customerId(1L)
                .agentId(loginUserId)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(1L)
                .statusCode(ConsultationStatus.IN_PROGRESS)
                .build();

        Consultation ended = Consultation.builder()
                .consultationId(consultationId)
                .customerId(1L)
                .agentId(loginUserId)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(1L)
                .statusCode(ConsultationStatus.DONE)
                .finalResultCode(ConsultationResult.DONE)
                .endedAt(endedAt)
                .build();

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.of(inProgress))
                .thenReturn(Optional.of(ended));

        when(consultationRepository.endIfInProgress(
                eq(consultationId),
                eq(ConsultationResult.DONE),
                any(Instant.class),
                eq(ConsultationStatus.IN_PROGRESS),
                eq(ConsultationStatus.DONE)
        )).thenReturn(1);

        when(dailyDoneCounterService.incrementToday()).thenReturn(3L);

        // when
        EndConsultationResponseDto response =
                consultationService.endConsultation(consultationId, loginUserId, null);

        // then
        assertThat(response.getConsultationId()).isEqualTo(consultationId);
        assertThat(response.getStatusCode()).isEqualTo("DONE");
        assertThat(response.getFinalResultCode()).isEqualTo("DONE");
        assertThat(response.getTodayDoneCount()).isEqualTo(3L);

        verify(dailyDoneCounterService, times(1)).incrementToday();
        verify(consultationAiProcessingService, times(1)).markPending(consultationId);
        verify(outboxEventService, times(1)).saveConsultationCompletedEvent(eq(consultationId), any());
    }

    @Test
    void complete_when_not_in_progress_should_not_increment_and_throw() {
        // given
        Long consultationId = 11L;
        Long loginUserId = 100L;

        Consultation beforeUpdate = Consultation.builder()
                .consultationId(consultationId)
                .agentId(loginUserId)
                .statusCode(ConsultationStatus.IN_PROGRESS)
                .build();

        Consultation latest = Consultation.builder()
                .consultationId(consultationId)
                .agentId(loginUserId)
                .statusCode(ConsultationStatus.DONE)
                .build();

        when(consultationRepository.findById(consultationId))
                .thenReturn(Optional.of(beforeUpdate))
                .thenReturn(Optional.of(latest));

        when(consultationRepository.endIfInProgress(
                eq(consultationId),
                eq(ConsultationResult.DONE),
                any(Instant.class),
                eq(ConsultationStatus.IN_PROGRESS),
                eq(ConsultationStatus.DONE)
        )).thenReturn(0);

        // when + then
        assertThatThrownBy(() -> consultationService.endConsultation(consultationId, loginUserId, null))
                .isInstanceOf(ApiException.class);

        verify(dailyDoneCounterService, never()).incrementToday();
        verify(consultationAiProcessingService, never()).markPending(anyLong());
        verify(outboxEventService, never()).saveConsultationCompletedEvent(anyLong(), any());
    }
}