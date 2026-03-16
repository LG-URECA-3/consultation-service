package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class ConsultationCacheServiceFallbackTest {

    @Test
    void getOrLoad_when_cache_miss_should_fallback_to_db_and_set_cache() throws Exception {
        ConsultationRepository consultationRepository = mock(ConsultationRepository.class);
        ConsultationMessageRepository consultationMessageRepository = mock(ConsultationMessageRepository.class);
        CustomerQueryService customerQueryService = mock(CustomerQueryService.class);
        RecentConsultationQueryService recentConsultationQueryService = mock(RecentConsultationQueryService.class);
        KnowledgeBaseQueryService knowledgeBaseQueryService = mock(KnowledgeBaseQueryService.class);
        StringRedisTemplate stringRedisTemplate = mock(StringRedisTemplate.class);
        ValueOperations<String, String> valueOperations = mock(ValueOperations.class);

        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        ConsultationCacheService service = new ConsultationCacheService(
                consultationRepository,
                consultationMessageRepository,
                customerQueryService,
                recentConsultationQueryService,
                knowledgeBaseQueryService,
                stringRedisTemplate,
                objectMapper
        );

        Long consultationId = 1L;
        Long customerId = 9999L;

        when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("consultation:context:" + consultationId)).thenReturn(null);
        when(consultationMessageRepository.findFirstByConsultationIdOrderByMessageSeqAsc(consultationId))
                .thenReturn(Optional.empty());

        Consultation consultation = Consultation.builder()
                .consultationId(consultationId)
                .customerId(customerId)
                .agentId(null)
                .statusCode(ConsultationStatus.WAITING)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .issueTypeId(null)
                .priorityCode(Priority.MID)
                .build();

        when(consultationRepository.findById(consultationId)).thenReturn(Optional.of(consultation));

        when(customerQueryService.getCustomerSummary(customerId)).thenReturn(
                new ConsultationContextCacheDto.CustomerDto(
                        customerId,
                        "신규 고객",
                        null,
                        null,
                        null,
                        0,
                        null,
                        null,
                        null
                )
        );

        when(recentConsultationQueryService.getRecentConsultations(customerId)).thenReturn(List.of());
        when(knowledgeBaseQueryService.getTopFaqs(ProductLineCode.MOBILE)).thenReturn(List.of());

        ConsultationContextCacheDto dto = service.getOrLoad(consultationId);

        assertThat(dto).isNotNull();
        assertThat(dto.customer().customerId()).isEqualTo(customerId);
        assertThat(dto.faqList()).isEmpty();

        verify(valueOperations, times(1))
                .set(eq("consultation:context:" + consultationId), anyString(), any());
    }
}