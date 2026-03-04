package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

import com.fasterxml.jackson.databind.ObjectMapper;

import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;

@SpringBootTest
class ConsultationCacheServiceTest {

    @Autowired
    private ConsultationCacheService consultationCacheService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void warmUpConsultationContext_should_store_cache_in_redis() throws Exception {
        // given
        Long consultationId = 1L;
        Long customerId = 1L;
        String key = "consultation:context:" + consultationId;

        stringRedisTemplate.delete(key);

        // when
        consultationCacheService.warmUpConsultationContext(consultationId, customerId);

        // then
        String cached = stringRedisTemplate.opsForValue().get(key);

        System.out.println("REDIS KEY = " + key);
        System.out.println("REDIS VALUE = " + cached);

        assertThat(cached).isNotNull();
        assertThat(cached).contains("\"consultationId\":1");
        assertThat(cached).contains("\"customer\"");
        assertThat(cached).contains("\"recentConsultations\"");
        assertThat(cached).contains("\"currentConsultation\"");
        assertThat(cached).contains("\"initialMessage\"");

        ConsultationContextCacheDto dto =
                objectMapper.readValue(cached, ConsultationContextCacheDto.class);

        assertThat(dto.consultationId()).isEqualTo(consultationId);
        assertThat(dto.customer()).isNotNull();
        assertThat(dto.currentConsultation()).isNotNull();
        assertThat(dto.currentConsultation().consultationId()).isEqualTo(consultationId);
        assertThat(dto.warmedAt()).isNotNull();

        // initialMessage는 데이터에 따라 null일 수도 있으니
        // 1번 상담에 메시지가 반드시 있다고 확신할 때만 아래 활성화
        // assertThat(dto.initialMessage()).isEqualTo("요금제 상담 받고 싶어요.");

        Long ttl = stringRedisTemplate.getExpire(key, TimeUnit.SECONDS);
        System.out.println("TTL = " + ttl);

        assertThat(ttl).isNotNull();
        assertThat(ttl).isPositive();
        assertThat(ttl).isLessThanOrEqualTo(1200L);
    }
}