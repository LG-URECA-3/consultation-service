package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@ExtendWith(MockitoExtension.class)
class ConsultationCacheServiceTest2 {

    @Mock ConsultationRepository consultationRepository;
    @Mock ConsultationMessageRepository consultationMessageRepository;
    @Mock CustomerQueryService customerQueryService;
    @Mock RecentConsultationQueryService recentConsultationQueryService;
    @Mock KnowledgeBaseQueryService knowledgeBaseQueryService;
    @Mock StringRedisTemplate stringRedisTemplate;
    @Mock ValueOperations<String, String> valueOperations;

    @Captor ArgumentCaptor<String> keyCaptor;
    @Captor ArgumentCaptor<String> valueCaptor;
    @Captor ArgumentCaptor<Duration> ttlCaptor;

    @Test
    void warmUpConsultationContext_when_new_customer_should_cache_payload_without_exception() {
        ObjectMapper objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());

        ConsultationCacheService cacheService = new ConsultationCacheService(
                consultationRepository,
                consultationMessageRepository,
                customerQueryService,
                recentConsultationQueryService,
                knowledgeBaseQueryService,
                stringRedisTemplate,
                objectMapper
        );

        Long consultationId = 1L;
        Long newCustomerId = 9999L;

        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(newCustomerId)
                .agentId(null)
                .statusCode(ConsultationStatus.WAITING)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(null)
                .priorityCode(Priority.MID)
                .build();

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));
        when(consultationMessageRepository.findFirstByConsultationIdOrderByMessageSeqAsc(consultationId))
                .thenReturn(Optional.empty());

        ConsultationContextCacheDto.CustomerDto defaultCustomer =
                new ConsultationContextCacheDto.CustomerDto(
                        newCustomerId,
                        "신규 고객",
                        null,
                        null,
                        null,
                        0,
                        null,
                        null,
                        null
                );

        when(customerQueryService.getCustomerSummary(newCustomerId)).thenReturn(defaultCustomer);
        when(recentConsultationQueryService.getRecentConsultations(newCustomerId)).thenReturn(List.of());
        when(knowledgeBaseQueryService.getTopFaqs(ProductLineCode.MOBILE)).thenReturn(List.of());
        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

        cacheService.warmUpConsultationContext(consultationId, newCustomerId);

        verify(valueOperations).set(keyCaptor.capture(), valueCaptor.capture(), ttlCaptor.capture());

        String key = keyCaptor.getValue();
        String json = valueCaptor.getValue();
        Duration ttl = ttlCaptor.getValue();

        assertThat(key).isEqualTo("consultation:context:" + consultationId);
        assertThat(ttl).isNotNull();
        assertThat(ttl.toMinutes()).isEqualTo(20);

        assertThat(json).contains("\"customerId\":" + newCustomerId);
        assertThat(json).contains("\"name\":\"신규 고객\"");
        assertThat(json).contains("\"consultationId\":" + consultationId);
        assertThat(json).contains("\"faqList\":[]");
    }
}