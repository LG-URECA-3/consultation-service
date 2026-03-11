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
import team.sangbu3jo.apimodule.outbox.service.OutboxEventService;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationCompletedEventPayload;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final ConsultationRecordRepository consultationRecordRepository;
    private final ApplicationEventPublisher eventPublisher;

    private final ConsultationQueueService consultationQueueService;
    private final ConsultationCacheService consultationCacheService;
    private final OutboxEventService outboxEventService;
    private final ConsultationAiProcessingService consultationAiProcessingService;

    private final DailyDoneCounterService dailyDoneCounterService;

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

        eventPublisher.publishEvent(
                new ConsultationCreatedEvent(saved.getConsultationId(), saved.getCustomerId())
        );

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

        try {
            consultationQueueService.removeWaitingConsultation(consultationId);
            consultationCacheService.evict(consultationId);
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

                    ConsultationContextCacheDto context = null;
                    try {
                        context = consultationCacheService.getConsultationContext(cid);
                    } catch (Exception e) {
                        log.warn("Cache read/deserialize failed. consultationId={}", cid, e);
                    }

                    if (context == null) {
                        try {
                            consultationCacheService.warmUpConsultationContext(cid, c.getCustomerId());
                            context = consultationCacheService.getConsultationContext(cid);
                        } catch (Exception e) {
                            log.warn("Cache warm-up failed (keep waiting queue). consultationId={}, customerId={}",
                                    cid, c.getCustomerId(), e);
                            return null;
                        }

                        if (context == null) {
                            log.warn("Cache still missing after warm-up (keep waiting queue). consultationId={}", cid);
                            return null;
                        }
                    }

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
        Long consultationId = consultationQueueService.getOldestWaitingConsultation();

        if (consultationId == null) {
            throw new ApiException(ErrorCode.NO_WAITING_CONSULTATION);
        }

        Consultation c = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        if (c.getStatusCode() != ConsultationStatus.WAITING) {
            try {
                consultationQueueService.removeWaitingConsultation(consultationId);
            } catch (Exception ignored) {
            }
            throw new ApiException(ErrorCode.NO_WAITING_CONSULTATION);
        }

        ConsultationContextCacheDto ctx = consultationCacheService.getOrLoad(consultationId);

        String customerName = (ctx != null && ctx.customer() != null) ? ctx.customer().name() : null;
        String initialMessage = (ctx != null) ? ctx.initialMessage() : null;

        Map<String, Object> meta = Map.of(
                "channelCode", c.getChannelCode() != null ? c.getChannelCode().name() : null,
                "productLineCode", c.getProductLineCode() != null ? c.getProductLineCode().name() : null,
                "priorityCode", c.getPriorityCode() != null ? c.getPriorityCode().name() : null,
                "createdAt", c.getCreatedAt(),
                "issueTypeId", c.getIssueTypeId()
        );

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
}