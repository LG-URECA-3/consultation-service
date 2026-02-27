package team.sangbu3jo.apimodule.consultation.application;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.api.AssignResponseDto;
import team.sangbu3jo.apimodule.consultation.api.ConsultationDetailResponseDto;
import team.sangbu3jo.apimodule.consultation.api.ConsultationListResponseDto;
import team.sangbu3jo.apimodule.consultation.api.CreateConsultationRequestDto;
import team.sangbu3jo.apimodule.consultation.api.CreateConsultationResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final ConsultationRecordRepository consultationRecordRepository;

    /**
     * 상담 접수 생성:
     * - consultations에 WAITING으로 생성
     * - initialMessage가 있으면 consultation_messages에 seq=1로 저장
     */
    @Transactional
    public CreateConsultationResponseDto create(CreateConsultationRequestDto req) {
        validateCreate(req);

        Instant now = Instant.now();

        Priority priority = (req.getPriority() == null) ? Priority.MID : req.getPriority();

        Consultation consultation = Consultation.builder()
                .customerId(req.getCustomerId())
                .agentId(null)
                .channelCode(req.getChannel())
                .productLineCode(req.getProductLineCode())
                .issueTypeId(req.getIssueTypeId())
                .statusCode(ConsultationStatus.WAITING)
                .finalResultCode(null)
                .priorityCode(priority)
                .parentConsultationId(null)
                .startedAt(null)
                .endedAt(null)
                .viewCount(0)
                // version/createdAt/updatedAt은 DB default가 있으니 null로 둬도 됨
                .build();

        Consultation saved = consultationRepository.save(consultation);

        // 초기 메시지 저장 (있으면)
        if (req.getInitialMessage() != null && !req.getInitialMessage().isBlank()) {
            int nextSeq = consultationMessageRepository.findMaxSeq(saved.getConsultationId()) + 1;

            ConsultationMessage msg = ConsultationMessage.builder()
                    .consultationId(saved.getConsultationId())
                    .senderType(SenderType.CUSTOMER)
                    .content(req.getInitialMessage().trim())
                    .messageSeq(nextSeq)
                    .sentAt(now)
                    .build();

            consultationMessageRepository.save(msg);
        }

        return new CreateConsultationResponseDto(
                saved.getConsultationId(),
                saved.getStatusCode().name(),
                now
        );
    }

    private void validateCreate(CreateConsultationRequestDto req) {
        if (req == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
        if (req.getCustomerId() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
        if (req.getChannel() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
        if (req.getProductLineCode() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);

        // TODO(선택): 고객 존재 여부 검증 (customers 엔티티/리포지토리 생기면 추가)
    }

    /**
     * WAITING 상태의 상담을 현재 상담사가 선점(assign)한다.
     * 동시 수락 방지를 위해 "조건부 update"로 1명만 성공하도록 한다.
     */
    @Transactional
    public AssignResponseDto assign(Long consultationId, Long loginUserId) {
        Instant now = Instant.now();

        int updated = consultationRepository.assignIfWaiting(
                consultationId,
                loginUserId,
                now,
                ConsultationStatus.WAITING,
                ConsultationStatus.IN_PROGRESS
        );

        if (updated == 0) {
            Consultation c = consultationRepository.findById(consultationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

            throw new ApiException(
                    ErrorCode.CONSULTATION_ALREADY_ASSIGNED,
                    Map.of(
                            "currentStatus", c.getStatusCode().name(),
                            "agentId", c.getAgentId()
                    )
            );
        }

        Consultation c = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        return AssignResponseDto.from(c);
    }

    // API-113 상담 목록 조회 (요약만)
    @Transactional(readOnly = true)
    public List<ConsultationListResponseDto> getConsultations(
            Instant startDate,
            Instant endDate,
            Long customerId,
            Long agentId,
            ConsultationStatus status
    ) {
        List<Consultation> consultations = consultationRepository.search(customerId, agentId, status, startDate, endDate);

        return consultations.stream()
                .map(c -> {
                    ConsultationRecord record = consultationRecordRepository
                            .findByConsultationId(c.getConsultationId())
                            .orElse(null);

                    String summaryStatus = (record != null) ? "DONE" : "PENDING";

                    return ConsultationListResponseDto.builder()
                            .consultationId(c.getConsultationId())
                            .customerId(c.getCustomerId())
                            .agentId(c.getAgentId())
                            .channelCode(c.getChannelCode())
                            .productLineCode(c.getProductLineCode())
                            .statusCode(c.getStatusCode())
                            .summaryText(record != null ? record.getSummaryText() : null)
                            .startedAt(c.getStartedAt())
                            .endedAt(c.getEndedAt())
                            .summaryStatus(summaryStatus)
                            .embeddingStatus(null) // TODO: ES 인덱싱 상태 연동 시 채우기
                            .build();
                })
                .toList();
    }

    // API-114 상담 상세 조회 (원문 + 요약 + 상태값)
    @Transactional(readOnly = true)
    public ConsultationDetailResponseDto getConsultationDetail(Long consultationId) {

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        ConsultationRecord record = consultationRecordRepository
                .findByConsultationId(consultationId)
                .orElse(null);

        List<ConsultationMessage> messages =
                consultationMessageRepository.findByConsultationIdOrderByMessageSeqAsc(consultationId);

        String summaryStatus = (record != null) ? "DONE" : "PENDING";

        return ConsultationDetailResponseDto.builder()
                .consultationId(consultation.getConsultationId())
                .customerId(consultation.getCustomerId())
                .agentId(consultation.getAgentId())
                .channelCode(consultation.getChannelCode())
                .productLineCode(consultation.getProductLineCode())
                .statusCode(consultation.getStatusCode())
                .startedAt(consultation.getStartedAt())
                .endedAt(consultation.getEndedAt())
                .summaryText(record != null ? record.getSummaryText() : null)
                .customerRequest(record != null ? record.getCustomerRequest() : null)
                .agentAction(record != null ? record.getAgentAction() : null)
                .messages(
                        messages.stream()
                                .map(m -> new ConsultationDetailResponseDto.MessageDto(
                                        m.getSenderType() != null ? m.getSenderType().name() : null,
                                        m.getContent(),
                                        m.getMessageSeq(),
                                        m.getSentAt()
                                ))
                                .toList()
                )
                .summaryStatus(summaryStatus)
                .embeddingStatus(null) // TODO: ES 인덱싱 상태 연동 시 채우기
                .build();
    }
}