package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.repository.*;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceCompleteTest {

    @Mock ConsultationRepository consultationRepository;
    @Mock ConsultationMessageRepository consultationMessageRepository;
    @Mock ConsultationRecordRepository consultationRecordRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock ConsultationQueueService consultationQueueService;

    @Mock DailyDoneCounterService dailyDoneCounterService;

    @InjectMocks ConsultationService consultationService;

    @Test
    void complete_when_in_progress_should_increment_today_counter() {
        // given
        Long consultationId = 10L;

        when(consultationRepository.completeIfInProgress(
                eq(consultationId),
                any(Instant.class),
                eq(ConsultationStatus.IN_PROGRESS),
                eq(ConsultationStatus.DONE)
        )).thenReturn(1);

        when(dailyDoneCounterService.incrementToday()).thenReturn(3L);

        // when
        long todayCount = consultationService.complete(consultationId);

        // then
        assertThat(todayCount).isEqualTo(3L);
        verify(dailyDoneCounterService, times(1)).incrementToday();
    }

    @Test
    void complete_when_not_in_progress_should_not_increment_and_throw() {
        // given
        Long consultationId = 11L;

        when(consultationRepository.completeIfInProgress(
                eq(consultationId),
                any(Instant.class),
                eq(ConsultationStatus.IN_PROGRESS),
                eq(ConsultationStatus.DONE)
        )).thenReturn(0);

        // complete 실패 시 service가 findById로 상태 확인 후 예외를 던지는 흐름이므로
        Consultation c = Consultation.builder()
                .consultationId(consultationId)
                .statusCode(ConsultationStatus.DONE)
                .build();

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(c));

        // when + then
        assertThatThrownBy(() -> consultationService.complete(consultationId))
                .isInstanceOf(ApiException.class);

        verify(dailyDoneCounterService, never()).incrementToday();
    }
}