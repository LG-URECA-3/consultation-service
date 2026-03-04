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
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationCacheService {

    private static final Duration TTL = Duration.ofMinutes(20);

    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final CustomerQueryService customerQueryService;
    private final RecentConsultationQueryService recentConsultationQueryService;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    //    상담 화면 진입 시 사용
    //    1) Redis에서 컨텍스트 조회
    //    2) 없거나(캐시 미스), Redis 장애/역직렬화 실패면 DB로 fallback
    //    3) fallback 결과는 Redis에 다시 저장 시도(TTL), 실패해도 무시

    public ConsultationContextCacheDto getOrLoad(Long consultationId) {
        String key = buildKey(consultationId);

        // 1) Redis hit 시도
        try {
            String cached = stringRedisTemplate.opsForValue().get(key);
            if (cached != null && !cached.isBlank()) {
                try {
                    return objectMapper.readValue(cached, ConsultationContextCacheDto.class);
                } catch (Exception e) {
                    // JSON 깨짐/스키마 변경 등 → fallback
                    log.warn("Cache payload deserialize failed. fallback to DB. key={}", key, e);
                }
            }
        } catch (Exception e) {
            // Redis 자체 장애 → fallback
            log.warn("Redis get failed. fallback to DB. key={}", key, e);
        }

        // 2) DB fallback: 기존 warmUp 로직과 동일하게 조립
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
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found: " + consultationId));

        ConsultationContextCacheDto.CustomerDto customer =
                customerQueryService.getCustomerSummary(customerId);

        List<ConsultationContextCacheDto.RecentConsultationDto> recentConsultations =
                recentConsultationQueryService.getRecentConsultations(customerId);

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

        ConsultationContextCacheDto cacheDto = new ConsultationContextCacheDto(
                consultationId,
                customer,
                recentConsultations,
                currentConsultation,
                initialMessage,
                Instant.now()
        );

        String key = buildKey(consultationId);
        String value = toJson(cacheDto);

        stringRedisTemplate.opsForValue().set(key, value, TTL);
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
                Instant.now()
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