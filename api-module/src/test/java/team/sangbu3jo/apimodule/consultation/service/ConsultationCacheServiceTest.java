package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest
class ConsultationCacheServiceTest {

    @Autowired
    private ConsultationCacheService consultationCacheService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Test
    void warmUpConsultationContext_should_store_cache_in_redis() {
        // given
        Long consultationId = 1L;
        Long customerId = 1L;
        String key = "consultation:context:" + consultationId;

        // 이전 데이터 제거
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

        Long ttl = stringRedisTemplate.getExpire(key);
        System.out.println("TTL = " + ttl);

        assertThat(ttl).isNotNull();
        assertThat(ttl).isPositive();
    }
}