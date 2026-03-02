package team.sangbu3jo.apimodule.consultation.service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Service
@RequiredArgsConstructor
public class ConsultationCacheService {

    private static final Duration TTL = Duration.ofMinutes(20);

    private final ConsultationRepository consultationRepository;
//    private final CustomerQueryService customerQueryService; // 예시
//    private final RecentConsultationQueryService recentConsultationQueryService; // 예시
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public void warmUpConsultationContext(Long consultationId, Long customerId) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation not found: " + consultationId));

//        ConsultationContextCacheDto.CustomerDto customer =
//                customerQueryService.getCustomerSummary(customerId);
//
//        List<ConsultationContextCacheDto.RecentConsultationDto> recentConsultations =
//                recentConsultationQueryService.getRecentConsultations(customerId);

        ConsultationContextCacheDto.CurrentConsultationDto currentConsultation =
                new ConsultationContextCacheDto.CurrentConsultationDto(
                        consultation.getConsultationId(),
                        consultation.getStatusCode().name(),
                        consultation.getChannelCode().name(),
                        consultation.getProductLineCode().name()
                );

        ConsultationContextCacheDto cacheDto = new ConsultationContextCacheDto(
                consultationId,
                customer,
                recentConsultations,
                currentConsultation,
                Instant.now()
        );

        String key = buildKey(consultationId);
        String value = toJson(cacheDto);

        stringRedisTemplate.opsForValue().set(key, value, TTL);
    }

    public void evict(Long consultationId) {
        stringRedisTemplate.delete(buildKey(consultationId));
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