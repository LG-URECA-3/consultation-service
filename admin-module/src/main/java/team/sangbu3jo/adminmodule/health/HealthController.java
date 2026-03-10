package team.sangbu3jo.adminmodule.health;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.sql.DataSource;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestController
@RequiredArgsConstructor
@Tag(name = "Health", description = "헬스 체크 API")
@RequestMapping("/admin/health")
public class HealthController {

    private static final String STATUS_UP = "UP";
    private static final String STATUS_DOWN = "DOWN";
    private static final String STATUS_UNKNOWN = "UNKNOWN";

    private final DataSource dataSource;
    private final Environment environment;

    @Operation(summary = "Admin 모듈 헬스 체크", description = "MySQL, Elasticsearch 연결 상태를 확인합니다.")
    @GetMapping
    public HealthCheckResponse health() {
        Map<String, String> components = new LinkedHashMap<>();

        boolean mysqlUp = checkMySql();
        components.put("mysql", mysqlUp ? STATUS_UP : STATUS_DOWN);

        String esStatus = checkElasticsearch();
        components.put("elasticsearch", esStatus);

        boolean allUp = mysqlUp && STATUS_UP.equals(esStatus);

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

    private String checkElasticsearch() {
        String uris = environment.getProperty("spring.elasticsearch.uris");
        if (uris == null || uris.isBlank()) {
            log.warn("Elasticsearch URI is not configured (spring.elasticsearch.uris)");
            return STATUS_UNKNOWN;
        }

        String[] parts = uris.split(",");
        String firstUri = parts[0].trim();
        if (firstUri.isEmpty()) {
            log.warn("Elasticsearch URI is empty");
            return STATUS_UNKNOWN;
        }

        String healthUrl = firstUri.endsWith("/") ? firstUri + "_cluster/health" : firstUri + "/_cluster/health";

        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(3))
                    .build();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(healthUrl))
                    .timeout(Duration.ofSeconds(3))
                    .GET()
                    .build();

            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());

            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return STATUS_UP;
            }

            log.warn("Elasticsearch health check HTTP status not OK: {}", response.statusCode());
            return STATUS_DOWN;
        } catch (Exception e) {
            log.warn("Elasticsearch health check failed", e);
            return STATUS_DOWN;
        }
    }
}

