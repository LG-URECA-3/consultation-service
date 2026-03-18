package team.sangbu3jo.apimodule.consultation.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.apimodule.consultation.cache.dto.FaqSessionCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationCacheService {

    private static final Duration TTL = Duration.ofHours(2);

    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final CustomerQueryService customerQueryService;
    private final RecentConsultationQueryService recentConsultationQueryService;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    // 상담 화면 진입 시 사용
    // 1) Redis에서 컨텍스트 조회
    // 2) 없거나(캐시 미스), Redis 장애/역직렬화 실패면 DB로 fallback
    // 3) fallback 결과는 Redis에 다시 저장 시도(TTL), 실패해도 무시
    public ConsultationContextCacheDto getOrLoad(Long consultationId) {
        String key = buildKey(consultationId);

        // 1) Redis hit 시도
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null && !cached.isBlank()) {
                try {
                    return objectMapper.readValue(cached, ConsultationContextCacheDto.class);
                } catch (Exception e) {
                    log.warn("Cache payload deserialize failed. fallback to DB. key={}", key, e);
                }
            }
        } catch (Exception e) {
            log.warn("Redis get failed. fallback to DB. key={}", key, e);
        }

        // 2) DB fallback
        ConsultationContextCacheDto loaded = loadFromDb(consultationId);

        // 3) Redis set 시도(실패해도 무시)
        try {
            String value = toJson(loaded);
            stringRedisTemplate.opsForValue().set(key, value, TTL);
        } catch (Exception e) {
            log.warn("Redis set failed (ignored). key={}", key, e);
        }

        return loaded;
    }

    public void warmUpConsultationContext(Long consultationId, Long customerId) {
        String key = buildKey(consultationId);

        // 이미 캐시가 있으면 faqList를 보존하면서 나머지만 갱신
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null && !cached.isBlank()) {
                ConsultationContextCacheDto existing = objectMapper.readValue(cached, ConsultationContextCacheDto.class);
                if (existing.faqList() != null && !existing.faqList().isEmpty()) {
                    // 고객 FAQ 피드백 데이터가 있으면 그대로 유지
                    ConsultationContextCacheDto fresh = loadFromDb(consultationId);
                    ConsultationContextCacheDto merged = new ConsultationContextCacheDto(
                            fresh.consultationId(),
                            fresh.customer(),
                            fresh.recentConsultations(),
                            fresh.currentConsultation(),
                            existing.faqList(),
                            fresh.initialMessage(),
                            fresh.warmedAt(),
                            existing.faqAiAnswer(),
                            existing.faqAiAnswerLiked()
                    );
                    stringRedisTemplate.opsForValue().set(key, toJson(merged), TTL);
                    return;
                }
            }
        } catch (Exception e) {
            log.warn("warmUp: failed to read existing cache, overwriting. key={}", key, e);
        }

        ConsultationContextCacheDto cacheDto = loadFromDb(consultationId);
        stringRedisTemplate.opsForValue().set(key, toJson(cacheDto), TTL);
    }

    public ConsultationContextCacheDto getConsultationContext(Long consultationId) {
        String value = stringRedisTemplate.opsForValue().get(buildKey(consultationId));

        if (value == null || value.isBlank()) {
            return null;
        }

        try {
            return objectMapper.readValue(value, ConsultationContextCacheDto.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize cache payload", e);
        }
    }

    public void updateFaqList(Long consultationId, List<ConsultationContextCacheDto.FaqDto> faqList, String aiAnswer, Boolean aiAnswerLiked) {
        String key = buildKey(consultationId);
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            ConsultationContextCacheDto existing = (cached != null && !cached.isBlank())
                    ? objectMapper.readValue(cached, ConsultationContextCacheDto.class)
                    : loadFromDb(consultationId);

            ConsultationContextCacheDto updated = new ConsultationContextCacheDto(
                    existing.consultationId(),
                    existing.customer(),
                    existing.recentConsultations(),
                    existing.currentConsultation(),
                    faqList,
                    existing.initialMessage(),
                    existing.warmedAt(),
                    aiAnswer != null ? aiAnswer : existing.faqAiAnswer(),
                    aiAnswerLiked != null ? aiAnswerLiked : existing.faqAiAnswerLiked()
            );
            stringRedisTemplate.opsForValue().set(key, toJson(updated), TTL);
        } catch (Exception e) {
            log.warn("Failed to update faqList in cache. key={}", key, e);
        }
    }

    public void storeFaqSession(String sessionId, List<ConsultationContextCacheDto.FaqDto> faqs, String aiAnswer, Boolean aiAnswerLiked) {
        String key = "faq:session:" + sessionId;
        try {
            stringRedisTemplate.opsForValue().set(key, toJson(new FaqSessionCacheDto(aiAnswer, aiAnswerLiked, faqs)), Duration.ofHours(1));
        } catch (Exception e) {
            log.warn("Failed to store faq session. key={}", key, e);
        }
    }

    public FaqSessionCacheDto popFaqSession(String sessionId) {
        String key = "faq:session:" + sessionId;
        try {
            String value = stringRedisTemplate.opsForValue().get(key);
            stringRedisTemplate.delete(key);
            if (value == null || value.isBlank()) return new FaqSessionCacheDto(null, null, List.of());
            return objectMapper.readValue(value, FaqSessionCacheDto.class);
        } catch (Exception e) {
            log.warn("Failed to pop faq session. key={}", key, e);
            return new FaqSessionCacheDto(null, null, List.of());
        }
    }

    public void evict(Long consultationId) {
        stringRedisTemplate.delete(buildKey(consultationId));
    }

    private ConsultationContextCacheDto loadFromDb(Long consultationId) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found: " + consultationId));

        Long customerId = consultation.getCustomerId();

        ConsultationContextCacheDto.CustomerDto customer =
                customerQueryService.getCustomerSummary(customerId);

        List<ConsultationContextCacheDto.RecentConsultationDto> recentConsultations =
                recentConsultationQueryService.getRecentConsultations(customerId);

        // faqList는 고객이 상담 전 FAQ 피드백 제출 시 updateFaqList()로 채워짐
        List<ConsultationContextCacheDto.FaqDto> faqList = List.of();

        String initialMessage = consultationMessageRepository
                .findFirstByConsultationIdOrderByMessageSeqAsc(consultationId)
                .map(ConsultationMessage::getContent)
                .orElse(null);

        ConsultationContextCacheDto.CurrentConsultationDto currentConsultation =
                new ConsultationContextCacheDto.CurrentConsultationDto(
                        consultation.getConsultationId(),
                        consultation.getCustomerId(),
                        consultation.getAgentId(),
                        consultation.getStatusCode() != null ? consultation.getStatusCode().name() : null,
                        consultation.getChannelCode() != null ? consultation.getChannelCode().name() : null,
                        consultation.getProductLineCode() != null ? consultation.getProductLineCode().name() : null,
                        consultation.getIssueTypeId(),
                        consultation.getPriorityCode() != null ? consultation.getPriorityCode().name() : null
                );

        return new ConsultationContextCacheDto(
                consultationId,
                customer,
                recentConsultations,
                currentConsultation,
                faqList,
                initialMessage,
                Instant.now(),
                null,
                null
        );
    }

    private String buildKey(Long consultationId) {
        return "consultation:context:" + consultationId;
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize cache payload", e);
        }
    }
}