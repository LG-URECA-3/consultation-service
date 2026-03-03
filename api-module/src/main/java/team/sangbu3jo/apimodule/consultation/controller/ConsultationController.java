package team.sangbu3jo.apimodule.consultation.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.dto.*;
import team.sangbu3jo.apimodule.consultation.service.ConsultationService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

    // 상담 수락(배정): WAITING인 상담을 현재 상담사가 선점한다.
    // 동시 수락 방지를 위해 1명만 성공(200), 나머지는 409를 반환한다.
    // @PostMapping("/{consultationId}/assign")
    // public ApiResponse<AssignResponseDto> assign(@PathVariable Long consultationId) {
    //     Long loginUserId = SecurityUtils.currentUserId(); // JWT 인증 방식에 맞게 추후 교체
    //     AssignResponseDto response = consultationService.assign(consultationId, loginUserId);
    //     return ApiResponse.ok(response);
    // }

    @PostMapping
    public ApiResponse<CreateConsultationResponseDto> create(@RequestBody CreateConsultationRequestDto request) {
        return ApiResponse.ok(consultationService.create(request));
    }

    // 테스트용, 해당 코드를 지우고 위의 상담 수락(배정) 을 열면 됨
    @PostMapping("/{consultationId}/assign")
    public ApiResponse<AssignResponseDto> assign(
            @PathVariable("consultationId") Long consultationId,
            @RequestHeader(name = "X-USER-ID") Long userId
    ) {
        return ApiResponse.ok(consultationService.assign(consultationId, userId));
    }

    /**
     * API-113 상담 목록 조회
     * GET /api/v1/consultations?startDate=&endDate=&customerId=&agentId=&status=
     *
     * - startDate/endDate: ISO-8601 Instant (예: 2026-02-27T00:00:00Z)
     * - 기간 필터는 startedAt 기준
     */
    @GetMapping
    public ApiResponse<List<ConsultationListResponseDto>> getConsultations(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,

            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) ConsultationStatus status
    ) {
        return ApiResponse.ok(
                consultationService.getConsultations(startDate, endDate, customerId, agentId, status)
        );
    }

    /**
     * API-114 상담 상세 조회
     * GET /api/v1/consultations/{consultationId}
     *
     * - 상담 원문(메시지), 요약(레코드), 상태값(summary/embedding) 포함
     */
    @GetMapping("/{consultationId}")
    public ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @PathVariable Long consultationId
    ) {
        return ApiResponse.ok(
                consultationService.getConsultationDetail(consultationId)
        );
    }


    @GetMapping("/api/consultations/waiting")
    public List<WaitingConsultationResponseDto> getWaitingConsultations(
            @RequestParam(defaultValue = "20") int limit
    ) {
        return consultationService.getWaitingConsultations(limit);
    }

    @GetMapping("/api/consultations/waiting/count")
    public WaitingQueueCountResponseDto getWaitingQueueCount() {
        return consultationService.getWaitingQueueCount();
    }
}