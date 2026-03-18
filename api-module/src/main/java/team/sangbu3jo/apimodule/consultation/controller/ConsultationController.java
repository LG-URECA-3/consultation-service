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
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.apimodule.consultation.controller.docs.ConsultationApiDocs;
import team.sangbu3jo.apimodule.consultation.dto.*;
import team.sangbu3jo.apimodule.consultation.service.ConsultationCacheService;
import team.sangbu3jo.apimodule.consultation.service.ConsultationService;
import team.sangbu3jo.apimodule.consultation.service.KnowledgeBaseCommandService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.apimodule.support.security.SecurityUtils;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/consultations")
public class ConsultationController implements ConsultationApiDocs {

    private final ConsultationService consultationService;
    private final KnowledgeBaseCommandService knowledgeBaseCommandService;
    private final ConsultationCacheService consultationCacheService;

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
            @PathVariable(name = "consultationId") Long consultationId
    ) {
        Long loginUserId = SecurityUtils.currentUserId();
        return ApiResponse.ok(consultationService.assign(consultationId, loginUserId));
    }

    @Override
    @GetMapping
    public ApiResponse<List<ConsultationListResponseDto>> getConsultations(
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,

            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,

            @RequestParam(name = "customerId", required = false) Long customerId,
            @RequestParam(name = "agentId", required = false) Long agentId,
            @RequestParam(name = "status", required = false) ConsultationStatus status
    ) {
        return ApiResponse.ok(
                consultationService.getConsultations(startDate, endDate, customerId, agentId, status)
        );
    }

    @Override
    @GetMapping("/{consultationId}")
    public ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @PathVariable(name = "consultationId") Long consultationId
    ) {
        return ApiResponse.ok(consultationService.getConsultationDetail(consultationId));
    }

    @Override
    @PostMapping("/{consultationId}/messages")
    public ApiResponse<SendConsultationMessageResponseDto> sendConsultationMessage(
            @PathVariable(name = "consultationId") Long consultationId,
            @RequestBody(required = false) SendConsultationMessageRequest request
    ) {
        SenderType senderType = request != null ? request.getSenderType() : null;

        return ApiResponse.ok(
                consultationService.sendConsultationMessage(
                        consultationId,
                        null,
                        request != null ? request.getContent() : null,
                        senderType
                )
        );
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
        return ApiResponse.ok(consultationService.removeWaitingConsultation(consultationId));
    }

    @Override
    @PostMapping("/match/oldest")
    public ApiResponse<MatchOldestResponseDto> matchOldest() {
        Long agentId = SecurityUtils.currentUserId();
        return ApiResponse.ok(consultationService.matchOldest(agentId));
    }

    @Override
    @PostMapping("/{consultationId}/end")
    public ApiResponse<EndConsultationResponseDto> endConsultation(
            @PathVariable Long consultationId,
            @RequestBody(required = false) EndConsultationRequest request
    ) {
        Long loginUserId = SecurityUtils.currentUserId();

        return ApiResponse.ok(
                consultationService.endConsultation(
                        consultationId,
                        loginUserId,
                        request != null ? request.getFinalResultCode() : null
                )
        );
    }

    @Override
    @GetMapping("/{consultationId}/context")
    public ApiResponse<ConsultationContextCacheDto> getConsultationContext(
            @PathVariable(name = "consultationId") Long consultationId
    ) {
        return ApiResponse.ok(consultationCacheService.getOrLoad(consultationId));
    }

    @PostMapping("/faq-sessions")
    public ApiResponse<Void> storeFaqSession(
            @RequestBody FaqSessionRequestDto request
    ) {
        List<ConsultationContextCacheDto.FaqDto> faqDtos = request.getFaqs() == null
                ? List.of()
                : request.getFaqs().stream()
                        .map(f -> new ConsultationContextCacheDto.FaqDto(
                                null, null, f.getQuestion(), f.getAnswer(), f.getLiked()))
                        .toList();
        consultationCacheService.storeFaqSession(request.getSessionId(), faqDtos, request.getAiAnswer(), request.getAiAnswerLiked());
        return ApiResponse.ok(null);
    }

    @Override
    @PostMapping("/{consultationId}/faq-feedback")
    public ApiResponse<KnowledgeBaseFeedbackResponseDto> submitFaqFeedback(
            @PathVariable Long consultationId,
            @RequestBody KnowledgeBaseFeedbackRequestDto request
    ) {
        return ApiResponse.ok(
                knowledgeBaseCommandService.saveFaqFeedback(consultationId, request)
        );
    }
}
