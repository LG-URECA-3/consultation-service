package team.sangbu3jo.apimodule.consultation.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.controller.docs.ConsultationApiDocs;
import team.sangbu3jo.apimodule.consultation.dto.AssignResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CompleteConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationDetailResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationListResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingQueueCountResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingQueueRemoveResponseDto;
import team.sangbu3jo.apimodule.consultation.service.ConsultationQueueService;
import team.sangbu3jo.apimodule.consultation.service.ConsultationService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.apimodule.support.security.SecurityUtils;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/consultations")
public class ConsultationController implements ConsultationApiDocs {

    private final ConsultationService consultationService;
    private final ConsultationQueueService consultationQueueService;

    @Override
    @PostMapping
    public ApiResponse<CreateConsultationResponseDto> create(
            @RequestBody CreateConsultationRequestDto request
    ) {
        return ApiResponse.ok(consultationService.create(request));
    }

    @Override
    @PostMapping("/{consultationId}/assign")
    public ApiResponse<AssignResponseDto> assign(
            @PathVariable("consultationId") Long consultationId
    ) {
        Long loginUserId = SecurityUtils.currentUserId();
        return ApiResponse.ok(consultationService.assign(consultationId, loginUserId));
    }

    @Override
    @PostMapping("/{consultationId}/complete")
    public ApiResponse<CompleteConsultationResponseDto> complete(
            @PathVariable Long consultationId
    ) {
        long todayDoneCount = consultationService.complete(consultationId);
        return ApiResponse.ok(new CompleteConsultationResponseDto(todayDoneCount));
    }

    @Override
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

    @Override
    @GetMapping("/{consultationId}")
    public ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @PathVariable Long consultationId
    ) {
        return ApiResponse.ok(consultationService.getConsultationDetail(consultationId));
    }

    @Override
    @GetMapping("/waiting")
    public ApiResponse<List<WaitingConsultationResponseDto>> getWaitingConsultations(
            @RequestParam(name = "limit", defaultValue = "20") int limit
    ) {
        return ApiResponse.ok(consultationService.getWaitingConsultations(limit));
    }

    @Override
    @GetMapping("/waiting/count")
    public ApiResponse<WaitingQueueCountResponseDto> getWaitingQueueCount() {
        return ApiResponse.ok(consultationService.getWaitingQueueCount());
    }

    @Override
    @DeleteMapping("/waiting/{consultationId}")
    public ApiResponse<WaitingQueueRemoveResponseDto> removeWaitingConsultation(
            @PathVariable(name = "consultationId") Long consultationId
    ) {
        boolean existed = consultationQueueService.isWaiting(consultationId);
        consultationQueueService.removeWaitingConsultation(consultationId);
        long waitingCount = consultationQueueService.getWaitingQueueSize();

        return ApiResponse.ok(
                new WaitingQueueRemoveResponseDto(consultationId, existed, waitingCount)
        );
    }

    @Override
    @PostMapping("/match/oldest")
    public ApiResponse<AssignResponseDto> matchOldest() {
        Long agentId = SecurityUtils.currentUserId();
        return ApiResponse.ok(consultationService.matchOldest(agentId));
    }
}