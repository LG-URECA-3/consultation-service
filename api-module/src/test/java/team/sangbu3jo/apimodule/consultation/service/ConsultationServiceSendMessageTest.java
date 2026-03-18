package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowableOfType;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import team.sangbu3jo.apimodule.consultation.dto.SendConsultationMessageResponseDto;
import team.sangbu3jo.apimodule.outbox.service.OutboxEventService;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@ExtendWith(MockitoExtension.class)
class ConsultationServiceSendMessageTest {

    @Mock ConsultationRepository consultationRepository;
    @Mock ConsultationMessageRepository consultationMessageRepository;
    @Mock ConsultationRecordRepository consultationRecordRepository;
    @Mock ApplicationEventPublisher eventPublisher;
    @Mock ConsultationQueueService consultationQueueService;
    @Mock ConsultationCacheService consultationCacheService;
    @Mock OutboxEventService outboxEventService;
    @Mock ConsultationAiProcessingService consultationAiProcessingService;
    @Mock CustomerLookupService customerLookupService;
    @Mock DailyDoneCounterService dailyDoneCounterService;

    @InjectMocks ConsultationService consultationService;

    @Test
    void sendConsultationMessage_should_save_message_when_assigned_agent_and_in_progress() {
        // given
        Long consultationId = 10L;
        Long loginUserId = 200L;
        Consultation consultation = buildInProgressConsultation(consultationId, loginUserId);

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));
        when(consultationMessageRepository.findMaxSeq(consultationId)).thenReturn(2);
        when(consultationMessageRepository.save(any(ConsultationMessage.class))).thenAnswer(invocation -> {
            ConsultationMessage msg = invocation.getArgument(0);
            return ConsultationMessage.builder()
                    .messageId(99L)
                    .consultationId(msg.getConsultationId())
                    .senderType(msg.getSenderType())
                    .content(msg.getContent())
                    .messageSeq(msg.getMessageSeq())
                    .sentAt(msg.getSentAt())
                    .build();
        });

        // when
        SendConsultationMessageResponseDto response =
                consultationService.sendConsultationMessage(
                        consultationId,
                        loginUserId,
                        "  안내드립니다.  ",
                        SenderType.AGENT
                );

        // then
        assertThat(response.getConsultationId()).isEqualTo(consultationId);
        assertThat(response.getMessageId()).isEqualTo(99L);
        assertThat(response.getSenderType()).isEqualTo(SenderType.AGENT.name());
        assertThat(response.getContent()).isEqualTo("안내드립니다.");
        assertThat(response.getMessageSeq()).isEqualTo(3);
        assertThat(response.getSentAt()).isNotNull();

        ArgumentCaptor<ConsultationMessage> captor = ArgumentCaptor.forClass(ConsultationMessage.class);
        verify(consultationMessageRepository).save(captor.capture());
        ConsultationMessage saved = captor.getValue();
        assertThat(saved.getSenderType()).isEqualTo(SenderType.AGENT);
        assertThat(saved.getContent()).isEqualTo("안내드립니다.");
        assertThat(saved.getMessageSeq()).isEqualTo(3);
        assertThat(saved.getSentAt()).isNotNull();
    }

    @Test
    void sendConsultationMessage_should_throw_when_content_is_blank() {
        // when
        ApiException ex = catchThrowableOfType(
                () -> consultationService.sendConsultationMessage(10L, 200L, "   ", SenderType.AGENT),
                ApiException.class
        );

        // then
        assertThat(ex).isNotNull();
        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.INVALID_REQUEST);
        verify(consultationRepository, never()).findById(any());
    }

    @Test
    void sendConsultationMessage_should_throw_when_not_assigned_agent() {
        // given
        Long consultationId = 10L;
        Consultation consultation = buildInProgressConsultation(consultationId, 300L);
        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));

        // when
        ApiException ex = catchThrowableOfType(
                () -> consultationService.sendConsultationMessage(
                        consultationId,
                        200L,
                        "상담 답변",
                        SenderType.AGENT
                ),
                ApiException.class
        );

        // then
        assertThat(ex).isNotNull();
        assertThat(ex.getErrorCode()).isEqualTo(ErrorCode.CONSULTATION_END_FORBIDDEN);
        verify(consultationMessageRepository, never()).findMaxSeq(any());
        verify(consultationMessageRepository, never()).save(any());
    }

    @Test
    void sendConsultationMessage_should_save_customer_message_when_sender_type_is_customer() {
        // given
        Long consultationId = 11L;
        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(100L)
                .agentId(300L)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(1L)
                .statusCode(ConsultationStatus.WAITING)
                .priorityCode(Priority.MID)
                .viewCount(0)
                .build();

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));
        when(consultationMessageRepository.findMaxSeq(consultationId)).thenReturn(1);
        when(consultationMessageRepository.save(any(ConsultationMessage.class))).thenAnswer(invocation -> {
            ConsultationMessage msg = invocation.getArgument(0);
            return ConsultationMessage.builder()
                    .messageId(100L)
                    .consultationId(msg.getConsultationId())
                    .senderType(msg.getSenderType())
                    .content(msg.getContent())
                    .messageSeq(msg.getMessageSeq())
                    .sentAt(msg.getSentAt())
                    .build();
        });

        // when
        SendConsultationMessageResponseDto response = consultationService.sendConsultationMessage(
                consultationId,
                999L,
                "고객 문의 메시지",
                SenderType.CUSTOMER
        );

        // then
        assertThat(response.getSenderType()).isEqualTo(SenderType.CUSTOMER.name());
        assertThat(response.getContent()).isEqualTo("고객 문의 메시지");
        assertThat(response.getMessageSeq()).isEqualTo(2);
    }

    private Consultation buildInProgressConsultation(Long consultationId, Long agentId) {
        return Consultation.builder()
                .consultationId(consultationId)
                .customerId(100L)
                .agentId(agentId)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(1L)
                .statusCode(ConsultationStatus.IN_PROGRESS)
                .priorityCode(Priority.MID)
                .startedAt(Instant.now())
                .viewCount(0)
                .build();
    }
}
