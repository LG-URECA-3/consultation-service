package team.sangbu3jo.apimodule.consultation.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.apimodule.consultation.dto.*;
import team.sangbu3jo.apimodule.consultation.event.ConsultationCreatedEvent;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.apimodule.outbox.service.OutboxEventService;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationCompletedEventPayload;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final ConsultationRecordRepository consultationRecordRepository;
    private final CustomerRepository customerRepository;
    private final ApplicationEventPublisher eventPublisher;

    private final ConsultationQueueService consultationQueueService;
    private final ConsultationCacheService consultationCacheService;
    private final OutboxEventService outboxEventService;
    private final ConsultationAiProcessingService consultationAiProcessingService;
    private final CustomerLookupService customerLookupService;

    private final DailyDoneCounterService dailyDoneCounterService;

    /**
     * 상담 접수 생성:
     * - consultations에 WAITING으로 생성
     * - initialMessage가 있으면 consultation_messages에 seq=1로 저장
     * - 커밋 후 후속 처리(대기열 등록, 캐시 워밍)는 이벤트로 넘김
     */
    @Transactional
    public CreateConsultationResponseDto create(CreateConsultationRequestDto req) {
        validateCreate(req);

        Instant now = Instant.now();
        Long resolvedCustomerId = customerLookupService.resolveCustomerId(
                req.getCustomerName(),
                req.getPhone()
        );

        long waitingCount = consultationRepository.countByCustomerIdAndStatusCode(
                resolvedCustomerId, ConsultationStatus.WAITING);
        if (waitingCount > 0) {
            throw new ApiException(ErrorCode.CONSULTATION_ALREADY_WAITING);
        }

        long inProgressCount = consultationRepository.countByCustomerIdAndStatusCode(
                resolvedCustomerId, ConsultationStatus.IN_PROGRESS);
        if (inProgressCount > 0) {
            throw new ApiException(ErrorCode.CONSULTATION_ALREADY_IN_PROGRESS);
        }

        Priority priority = (req.getPriority() == null) ? Priority.MID : req.getPriority();

        Consultation consultation = Consultation.builder()
                .customerId(resolvedCustomerId)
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
                .build();

        Consultation saved = consultationRepository.save(consultation);

        if (req.getInitialMessage() != null && !req.getInitialMessage().isBlank()) {
            Integer maxSeq = consultationMessageRepository.findMaxSeq(saved.getConsultationId());
            int nextSeq = (maxSeq == null ? 0 : maxSeq) + 1;

            ConsultationMessage msg = ConsultationMessage.builder()
                    .consultationId(saved.getConsultationId())
                    .senderType(SenderType.CUSTOMER)
                    .content(req.getInitialMessage().trim())
                    .messageSeq(nextSeq)
                    .sentAt(now)
                    .build();

            consultationMessageRepository.save(msg);
        }

        log.info("[FAQ] create() received faqSessionId={}, consultationId={}", req.getFaqSessionId(), saved.getConsultationId());

        eventPublisher.publishEvent(
                new ConsultationCreatedEvent(saved.getConsultationId(), saved.getCustomerId(), req.getFaqSessionId())
        );

        return new CreateConsultationResponseDto(
                saved.getConsultationId(),
                saved.getStatusCode().name(),
                now
        );
    }

    private void validateCreate(CreateConsultationRequestDto req) {
        if (req == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
        if (req.getCustomerName() == null || req.getCustomerName().isBlank()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
        if (req.getPhone() == null || req.getPhone().isBlank()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }
        if (req.getChannel() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
        if (req.getProductLineCode() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
    }

    private boolean notBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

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

        // assign 성공했으니 대기열에서 제거 (표시용 데이터 정리)
        try {
            consultationQueueService.removeWaitingConsultation(consultationId);
//            consultationCacheService.evict(consultationId);
        } catch (Exception e) {
            log.error("Failed to remove waiting consultation from queue. consultationId={}", consultationId, e);
        }

        Consultation c = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        return AssignResponseDto.from(c);
    }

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

                    String customerName = customerRepository.findById(c.getCustomerId())
                            .map(customer -> customer.getName())
                            .orElse(null);

                    String firstMessage = consultationMessageRepository
                            .findFirstByConsultationIdOrderByMessageSeqAsc(c.getConsultationId())
                            .map(msg -> msg.getContent())
                            .orElse(null);

                    return ConsultationListResponseDto.builder()
                            .consultationId(c.getConsultationId())
                            .customerId(c.getCustomerId())
                            .customerName(customerName)
                            .agentId(c.getAgentId())
                            .channelCode(c.getChannelCode())
                            .productLineCode(c.getProductLineCode())
                            .statusCode(c.getStatusCode())
                            .summaryText(record != null ? record.getSummaryText() : null)
                            .firstMessage(firstMessage)
                            .startedAt(c.getStartedAt())
                            .endedAt(c.getEndedAt())
                            .summaryStatus(summaryStatus)
                            .embeddingStatus(null)
                            .build();
                })
                .toList();
    }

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
                .embeddingStatus(null)
                .build();
    }

    @Transactional
    public SendConsultationMessageResponseDto sendConsultationMessage(
            Long consultationId,
            Long loginUserId,
            String content,
            SenderType senderType
    ) {
        if (!notBlank(content)) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("message", "메시지 내용은 필수입니다.")
            );
        }

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        SenderType resolvedSenderType = senderType != null ? senderType : SenderType.AGENT;

        if (resolvedSenderType == SenderType.SYSTEM) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("message", "SYSTEM 발신 메시지는 API로 등록할 수 없습니다.")
            );
        }

        if (resolvedSenderType == SenderType.AGENT && loginUserId != null) {
            validateMessageAuthority(consultation, loginUserId);
        }

        validateMessageStatus(consultation, resolvedSenderType);

        Instant now = Instant.now();
        int nextSeq = consultationMessageRepository.findMaxSeq(consultationId) + 1;

        ConsultationMessage saved = consultationMessageRepository.save(
                ConsultationMessage.builder()
                        .consultationId(consultationId)
                        .senderType(resolvedSenderType)
                        .content(content.trim())
                        .messageSeq(nextSeq)
                        .sentAt(now)
                        .build()
        );

        return new SendConsultationMessageResponseDto(
                saved.getConsultationId(),
                saved.getMessageId(),
                saved.getSenderType() != null ? saved.getSenderType().name() : null,
                saved.getContent(),
                saved.getMessageSeq(),
                saved.getSentAt()
        );
    }

    @Transactional(readOnly = true)
    public List<WaitingConsultationResponseDto> getWaitingConsultations(int limit) {
        List<Long> waitingIds = consultationQueueService.getWaitingConsultationIds(limit);

        if (waitingIds.isEmpty()) {
            return List.of();
        }

        List<Consultation> consultations = consultationRepository.findAllByConsultationIdIn(waitingIds);

        Map<Long, Consultation> consultationMap = consultations.stream()
                .collect(java.util.stream.Collectors.toMap(Consultation::getConsultationId, c -> c));

        return waitingIds.stream()
                .map(consultationMap::get)
                .filter(java.util.Objects::nonNull)
                .map(c -> {
                    Long cid = c.getConsultationId();

                    // 1) 큐에 있지만 DB상 WAITING이 아니면 큐 정리 + 제외
                    if (c.getStatusCode() != ConsultationStatus.WAITING) {
                        try {
                            consultationQueueService.removeWaitingConsultation(cid);
                            log.info("Removed from waiting queue because DB status is not WAITING. consultationId={}, status={}",
                                    cid, c.getStatusCode());
                        } catch (Exception e) {
                            log.warn("Failed to remove from waiting queue (ignored). consultationId={}", cid, e);
                        }
                        return null;
                    }

                    // 2) 캐시 조회
                    ConsultationContextCacheDto context = null;
                    try {
                        context = consultationCacheService.getConsultationContext(cid);
                    } catch (Exception e) {
                        log.warn("Cache read/deserialize failed. consultationId={}", cid, e);
                    }

                    // 3) 캐시 없으면: DB 기준으로 판단
                    if (context == null) {
                        // DB row 존재 + WAITING이면 => 캐시 warm-up 시도 후 다시 조회
                        try {
                            consultationCacheService.warmUpConsultationContext(cid, c.getCustomerId());
                            context = consultationCacheService.getConsultationContext(cid);
                        } catch (Exception e) {
                            // warm-up 실패는 큐 제거 사유가 아님 (대기열은 유지)
                            log.warn("Cache warm-up failed (keep waiting queue). consultationId={}, customerId={}",
                                    cid, c.getCustomerId(), e);
                            return null; // null 필드 내려주기 싫으면 제외
                        }

                        // warm-up 후에도 없으면(이상 케이스): 큐는 유지하되 응답에서는 제외
                        if (context == null) {
                            log.warn("Cache still missing after warm-up (keep waiting queue). consultationId={}", cid);
                            return null;
                        }
                    }

                    // 4) DTO 구성
                    String customerName = (context.customer() != null) ? context.customer().name() : null;

                    String channelCode = c.getChannelCode() != null ? c.getChannelCode().name() : null;
                    String productLineCode = c.getProductLineCode() != null ? c.getProductLineCode().name() : null;
                    String statusCode = c.getStatusCode() != null ? c.getStatusCode().name() : null;
                    String priorityCode = c.getPriorityCode() != null ? c.getPriorityCode().name() : null;

                    if (context.currentConsultation() != null) {
                        channelCode = context.currentConsultation().channelCode();
                        productLineCode = context.currentConsultation().productLineCode();
                        statusCode = context.currentConsultation().statusCode();
                        priorityCode = context.currentConsultation().priorityCode();
                    }

                    return WaitingConsultationResponseDto.builder()
                            .consultationId(cid)
                            .customerId(c.getCustomerId())
                            .customerName(customerName)
                            .agentId(c.getAgentId())
                            .channelCode(channelCode)
                            .productLineCode(productLineCode)
                            .statusCode(statusCode)
                            .priorityCode(priorityCode)
                            .initialMessage(context.initialMessage())
                            .createdAt(c.getCreatedAt())
                            .build();
                })
                .filter(java.util.Objects::nonNull)
                .toList();
    }

    @Transactional(readOnly = true)
    public WaitingQueueCountResponseDto getWaitingQueueCount() {
        long count = consultationQueueService.getWaitingQueueSize();
        return new WaitingQueueCountResponseDto(count);
    }

    /**
     * 대기열 삭제:
     * - Redis queue에서 제거
     * - DB에서는 WAITING -> CANCELED 상태로 변경
     * - cache도 함께 정리
     */
    @Transactional
    public WaitingQueueRemoveResponseDto removeWaitingConsultation(Long consultationId) {
        Instant now = Instant.now();

        int updated = consultationRepository.cancelIfWaiting(
                consultationId,
                now,
                ConsultationStatus.WAITING,
                ConsultationStatus.CANCELED
        );

        if (updated == 0) {
            Consultation consultation = consultationRepository.findById(consultationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("currentStatus", consultation.getStatusCode() != null ? consultation.getStatusCode().name() : null)
            );
        }

        try {
            consultationQueueService.removeWaitingConsultation(consultationId);
        } catch (Exception e) {
            log.warn("Failed to remove waiting consultation from queue. consultationId={}", consultationId, e);
        }

        try {
            consultationCacheService.evict(consultationId);
        } catch (Exception e) {
            log.warn("Failed to evict waiting consultation cache. consultationId={}", consultationId, e);
        }

        long waitingCount = consultationQueueService.getWaitingQueueSize();

        return new WaitingQueueRemoveResponseDto(
                consultationId,
                true,
                waitingCount
        );
    }

    @Transactional(readOnly = true)
    public MatchOldestResponseDto matchOldest(Long agentId) {
        // 1) 가장 오래된 대기 상담 ID 조회(큐에서 제거 X)
        Long consultationId = consultationQueueService.getOldestWaitingConsultation();

        if (consultationId == null) {
            throw new ApiException(ErrorCode.NO_WAITING_CONSULTATION);
        }

        // 2) DB에서 상담 조회
        Consultation c = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        // 3) DB 상태가 WAITING 아니면(정합성 깨짐) -> 큐 정리 후 "없음" 처리
        if (c.getStatusCode() != ConsultationStatus.WAITING) {
            try {
                consultationQueueService.removeWaitingConsultation(consultationId);
            } catch (Exception ignored) {
            }
            throw new ApiException(ErrorCode.NO_WAITING_CONSULTATION);
        }

        // 4) 팝업에 보여줄 데이터 만들기
        // 캐시가 없으면 DB fallback + 캐시 재적재
        ConsultationContextCacheDto ctx = consultationCacheService.getOrLoad(consultationId);

        String customerName = (ctx != null && ctx.customer() != null) ? ctx.customer().name() : null;
        String initialMessage = (ctx != null) ? ctx.initialMessage() : null;

        // 5) 확장 가능한 meta

        Map<String, Object> meta = new java.util.LinkedHashMap<>();
        meta.put("channelCode", c.getChannelCode() != null ? c.getChannelCode().name() : null);
        meta.put("productLineCode", c.getProductLineCode() != null ? c.getProductLineCode().name() : null);
        meta.put("priorityCode", c.getPriorityCode() != null ? c.getPriorityCode().name() : null);
        meta.put("createdAt", c.getCreatedAt());
        meta.put("issueTypeId", c.getIssueTypeId());

        return MatchOldestResponseDto.of(consultationId, customerName, initialMessage, meta);
    }

    @Transactional
    public EndConsultationResponseDto endConsultation(
            Long consultationId,
            Long loginUserId,
            ConsultationResult finalResultCode
    ) {
        Instant now = Instant.now();
        ConsultationResult resolvedFinalResult =
                finalResultCode != null ? finalResultCode : ConsultationResult.DONE;

        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        validateEndAuthority(consultation, loginUserId);

        int updated = consultationRepository.endIfInProgress(
                consultationId,
                resolvedFinalResult,
                now,
                ConsultationStatus.IN_PROGRESS,
                ConsultationStatus.DONE
        );

        if (updated == 0) {
            Consultation latest = consultationRepository.findById(consultationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("currentStatus", latest.getStatusCode() != null ? latest.getStatusCode().name() : null)
            );
        }

        Consultation endedConsultation = consultationRepository.findById(consultationId)
            .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        try {
            consultationCacheService.evict(consultationId);
        } catch (Exception e) {
            log.warn("Failed to evict consultation cache after end. consultationId={}", consultationId, e);
        }
    
        consultationAiProcessingService.markPending(consultationId);
    
        ConsultationCompletedEventPayload payload = new ConsultationCompletedEventPayload(
                endedConsultation.getConsultationId(),
                endedConsultation.getCustomerId(),
                endedConsultation.getAgentId(),
                endedConsultation.getChannelCode().name(),
                endedConsultation.getProductLineCode().name(),
                endedConsultation.getIssueTypeId(),
                endedConsultation.getEndedAt()
        );

        outboxEventService.saveConsultationCompletedEvent(consultationId, payload);

        long todayDoneCount = dailyDoneCounterService.incrementToday();

        return new EndConsultationResponseDto(
                endedConsultation.getConsultationId(),
                endedConsultation.getStatusCode().name(),
                endedConsultation.getFinalResultCode() != null ? endedConsultation.getFinalResultCode().name() : null,
                endedConsultation.getEndedAt(),
                todayDoneCount
        );
    }

    private void validateEndable(Consultation consultation) {
        if (consultation.getStatusCode() == ConsultationStatus.DONE) {
            throw new IllegalStateException("이미 종료된 상담입니다. consultationId=" + consultation.getConsultationId());
        }

        if (consultation.getStatusCode() != ConsultationStatus.IN_PROGRESS) {
            throw new IllegalStateException("진행 중인 상담만 종료할 수 있습니다. consultationId=" + consultation.getConsultationId());
        }
    }

    private void validateEndAuthority(Consultation consultation, Long loginUserId) {
        if (consultation.getAgentId() == null || !consultation.getAgentId().equals(loginUserId)) {
            throw new ApiException(
                    ErrorCode.CONSULTATION_END_FORBIDDEN,
                    Map.of(
                            "message", "해당 상담을 종료할 권한이 없습니다.",
                            "consultationId", consultation.getConsultationId(),
                            "agentId", consultation.getAgentId(),
                            "loginUserId", loginUserId
                    )
            );
        }
    }

    private void validateMessageAuthority(Consultation consultation, Long loginUserId) {
        if (consultation.getAgentId() == null || !consultation.getAgentId().equals(loginUserId)) {
            throw new ApiException(
                    ErrorCode.CONSULTATION_END_FORBIDDEN,
                    Map.of(
                            "message", "해당 상담에 메시지를 등록할 권한이 없습니다.",
                            "consultationId", consultation.getConsultationId(),
                            "agentId", consultation.getAgentId(),
                            "loginUserId", loginUserId
                    )
            );
        }
    }

    private void validateMessageStatus(Consultation consultation, SenderType senderType) {
        ConsultationStatus status = consultation.getStatusCode();

        boolean invalidStatus = switch (senderType) {
            case AGENT -> status != ConsultationStatus.IN_PROGRESS;
            case CUSTOMER -> status == ConsultationStatus.DONE || status == ConsultationStatus.CANCELED;
            case SYSTEM -> true;
        };

        if (invalidStatus) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("currentStatus", status != null ? status.name() : null)
            );
        }
    }
}
