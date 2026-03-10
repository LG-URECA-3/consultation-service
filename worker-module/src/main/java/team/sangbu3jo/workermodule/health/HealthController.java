package team.sangbu3jo.workermodule.health;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.sql.DataSource;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.DescribeClusterResult;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController("workerHealthController")
@RequiredArgsConstructor
@Tag(name = "Health", description = "헬스 체크 API")
@RequestMapping("/worker/health")
public class HealthController {

    private static final String STATUS_UP = "UP";
    private static final String STATUS_DOWN = "DOWN";

    private final DataSource dataSource;
    private final KafkaAdmin kafkaAdmin;

    @Operation(summary = "Worker 모듈 헬스 체크", description = "MySQL, Kafka 연결 상태를 확인합니다.")
    @GetMapping
    public HealthCheckResponse health() {
        Map<String, String> components = new LinkedHashMap<>();

        boolean mysqlUp = checkMySql();
        components.put("mysql", mysqlUp ? STATUS_UP : STATUS_DOWN);

        boolean kafkaUp = checkKafka();
        components.put("kafka", kafkaUp ? STATUS_UP : STATUS_DOWN);

        boolean allUp = mysqlUp && kafkaUp;

        return new HealthCheckResponse(
                allUp ? STATUS_UP : STATUS_DOWN,
                components
        );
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

