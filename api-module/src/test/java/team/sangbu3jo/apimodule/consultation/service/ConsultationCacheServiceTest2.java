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
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@ExtendWith(MockitoExtension.class)
class ConsultationCacheServiceNewCustomerTest {

    @Mock ConsultationRepository consultationRepository;
    @Mock ConsultationMessageRepository consultationMessageRepository;
    @Mock CustomerQueryService customerQueryService;
    @Mock RecentConsultationQueryService recentConsultationQueryService;
    @Mock StringRedisTemplate stringRedisTemplate;

    // opsForValue() 반환용
    @Mock ValueOperations<String, String> valueOperations;

    @Captor ArgumentCaptor<String> keyCaptor;
    @Captor ArgumentCaptor<String> valueCaptor;
    @Captor ArgumentCaptor<Duration> ttlCaptor;

    @Test
    void warmUpConsultationContext_when_new_customer_should_cache_payload_without_exception() {
        // given
      ObjectMapper objectMapper = new ObjectMapper()
          .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        ConsultationCacheService cacheService = new ConsultationCacheService(
                consultationRepository,
                consultationMessageRepository,
                customerQueryService,
                recentConsultationQueryService,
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

        // 신규 고객 기본 CustomerDto
        ConsultationContextCacheDto.CustomerDto defaultCustomer =
                new ConsultationContextCacheDto.CustomerDto(
                        newCustomerId,
                        "신규 고객",
                        null,
                        null,
                        null,
                        0,
                        null,
                        null
                );

        when(customerQueryService.getCustomerSummary(newCustomerId)).thenReturn(defaultCustomer);
        when(recentConsultationQueryService.getRecentConsultations(newCustomerId)).thenReturn(List.of());

        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

        // when
        cacheService.warmUpConsultationContext(consultationId, newCustomerId);

        // then: Redis set 호출됐는지 + payload에 신규 고객이 들어갔는지
        verify(valueOperations).set(keyCaptor.capture(), valueCaptor.capture(), ttlCaptor.capture());

        String key = keyCaptor.getValue();
        String json = valueCaptor.getValue();
        Duration ttl = ttlCaptor.getValue();

        assertThat(key).isEqualTo("consultation:context:" + consultationId);
        assertThat(ttl).isNotNull();
        assertThat(ttl.toMinutes()).isEqualTo(20); // ConsultationCacheService TTL=20분 :contentReference[oaicite:0]{index=0}

        // payload 검증(문자열로 간단히)
        assertThat(json).contains("\"customerId\":" + newCustomerId);
        assertThat(json).contains("\"name\":\"신규 고객\"");
        assertThat(json).contains("\"consultationId\":" + consultationId);
    }
}