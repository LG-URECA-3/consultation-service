package team.sangbu3jo.adminmodule.health;

import java.util.Map;

import lombok.Getter;

@Getter
public class HealthCheckResponse {

    /**
     * 전체 상태 (모든 구성 요소가 UP 이면 UP, 하나라도 DOWN 이면 DOWN).
     */
    private final String status;

    /**
     * 구성 요소별 상태 (예: mysql, elasticsearch 등).
     * 값은 "UP", "DOWN", "UNKNOWN" 등 단순 문자열로 표현합니다.
     */
    private final Map<String, String> components;

    public HealthCheckResponse(String status, Map<String, String> components) {
        this.status = status;
        this.components = components;
    }
}

