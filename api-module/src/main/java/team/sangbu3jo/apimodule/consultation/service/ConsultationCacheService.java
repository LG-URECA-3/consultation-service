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
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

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