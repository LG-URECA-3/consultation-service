package team.sangbu3jo.apimodule.health;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import team.sangbu3jo.apimodule.support.api.ApiResponse;

@Slf4j
@RestController("apiHealthController")
@RequiredArgsConstructor
@Tag(name = "Health", description = "헬스 체크 API")
@RequestMapping("/api/health")
public class HealthController {

    private static final String STATUS_UP = "UP";
    private static final String STATUS_DOWN = "DOWN";

    private final StringRedisTemplate stringRedisTemplate;
    private final DataSource dataSource;
    private final KafkaAdmin kafkaAdmin;

    @Operation(summary = "API 모듈 헬스 체크", description = "Redis, MySQL, Kafka 연결 상태를 확인합니다.")
    @GetMapping("/api/health")
    public ApiResponse<HealthCheckResponse> health() {
        Map<String, String> components = new LinkedHashMap<>();

        boolean redisUp = checkRedis();
        components.put("redis", redisUp ? STATUS_UP : STATUS_DOWN);

        boolean mysqlUp = checkMySql();
        components.put("mysql", mysqlUp ? STATUS_UP : STATUS_DOWN);

        boolean kafkaUp = checkKafka();
        components.put("kafka", kafkaUp ? STATUS_UP : STATUS_DOWN);

        boolean allUp = redisUp && mysqlUp && kafkaUp;

        HealthCheckResponse response = new HealthCheckResponse(
                allUp ? STATUS_UP : STATUS_DOWN,
                components
        );

        return ApiResponse.ok(response);
    }

    private boolean checkRedis() {
        try {
            stringRedisTemplate.opsForValue().get("health:ping");
            return true;
        } catch (Exception e) {
            log.warn("Redis health check failed", e);
            return false;
        }
    }

    private boolean checkMySql() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(1);
        } catch (SQLException e) {
            log.warn("MySQL health check failed", e);
            return false;
        }
    }

    private boolean checkKafka() {
        try (AdminClient client = AdminClient.create(kafkaAdmin.getConfigurationProperties())) {
            DescribeClusterResult result = client.describeCluster();
            result.nodes().get(3, TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            log.warn("Kafka health check failed", e);
            return false;
        }
    }
}

