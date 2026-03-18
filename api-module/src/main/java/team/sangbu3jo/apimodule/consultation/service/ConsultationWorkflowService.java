package team.sangbu3jo.apimodule.consultation.service;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationWorkflowService {

    private final ConsultationQueueService consultationQueueService;
    private final ConsultationCacheService consultationCacheService;
    private final ConsultationRepository consultationRepository;

    public void handleCreated(Long consultationId, Long customerId, String faqSessionId) {
        Instant createdAt = consultationRepository.findById(consultationId)
                .map(Consultation::getCreatedAt)
                .orElse(Instant.now());
        // 1. queue가 더 중요하므로 먼저 등록
        try {
            consultationQueueService.enqueueWaitingConsultation(consultationId, createdAt);
            log.info("Successfully enqueued waiting consultation. consultationId={}", consultationId);
        } catch (Exception e) {
            log.error("Failed to enqueue waiting consultation. consultationId={}", consultationId, e);

            // queue 등록 실패 시 cache warm-up은 시도하지 않음
            // 이유:
            // - queue에 없는 상담이 캐시에만 존재하는 어색한 상태를 막기 위함
            // - 대기열 등록이 캐시 적재보다 더 핵심 기능임
            return;
        }

        // 2. queue 성공한 경우에만 cache warm-up 수행
        try {
            consultationCacheService.warmUpConsultationContext(consultationId, customerId);
            log.info("Successfully warmed consultation cache. consultationId={}, customerId={}",
                    consultationId, customerId);
        } catch (Exception e) {
            log.error("Failed to warm consultation cache. consultationId={}, customerId={}",
                    consultationId, customerId, e);
        }

        // 3. warmUp 이후에 faq session 연결 (캐시가 이미 존재하므로 loadFromDb 불필요)
        log.info("[FAQ] handleCreated faqSessionId={}, consultationId={}", faqSessionId, consultationId);
        if (faqSessionId != null && !faqSessionId.isBlank()) {
            try {
                var sessionData = consultationCacheService.popFaqSession(faqSessionId);
                log.info("[FAQ] popFaqSession result size={}, sessionId={}", sessionData.faqs().size(), faqSessionId);
                if (!sessionData.faqs().isEmpty()) {
                    consultationCacheService.updateFaqList(consultationId, sessionData.faqs(), sessionData.aiAnswer(), sessionData.aiAnswerLiked());
                    log.info("Linked faq session to consultation. consultationId={}, faqCount={}", consultationId, sessionData.faqs().size());
                }
            } catch (Exception e) {
                log.warn("Failed to link faq session after warmUp. consultationId={}, sessionId={}", consultationId, faqSessionId, e);
            }
        }
    }
}