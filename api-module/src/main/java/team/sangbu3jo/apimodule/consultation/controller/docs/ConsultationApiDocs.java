package team.sangbu3jo.apimodule.consultation.controller.docs;

import java.time.Instant;
import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import team.sangbu3jo.apimodule.consultation.dto.AssignResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CompleteConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationDetailResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationListResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingQueueCountResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingQueueRemoveResponseDto;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@Tag(name = "Consultation", description = "상담 관리 API")
public interface ConsultationApiDocs {

    @Operation(
            summary = "상담 생성",
            description = """
                    고객의 상담 요청을 생성합니다.
                    - 새 상담은 WAITING 상태로 저장됩니다.
                    - initialMessage가 있으면 첫 상담 메시지도 함께 저장됩니다.
                    - 커밋 이후 대기열 등록 및 후처리는 이벤트로 처리됩니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 생성 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 생성 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 101,
                                                "status": "WAITING",
                                                "createdAt": "2026-03-03T02:13:21Z"
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<CreateConsultationResponseDto> create(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "상담 생성 요청 정보",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 생성 요청",
                                    value = """
                                            {
                                              "customerId": 1,
                                              "channel": "CHAT",
                                              "productLineCode": "MOBILE",
                                              "issueTypeId": 1,
                                              "priority": "MID",
                                              "initialMessage": "상담 신청합니다."
                                            }
                                            """
                            )
                    )
            )
            CreateConsultationRequestDto request
    );

    @Operation(summary = "상담 배정(수동)")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<AssignResponseDto> assign(
            @Parameter(description = "배정할 상담 ID", example = "11")
            Long consultationId
    );

    @Operation(summary = "상담 완료")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<CompleteConsultationResponseDto> complete(
            @Parameter(description = "완료 처리할 상담 ID", example = "14")
            Long consultationId
    );

    @Operation(summary = "상담 목록 조회")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<List<ConsultationListResponseDto>> getConsultations(
            @Parameter(description = "조회 시작 일시(ISO-8601)", example = "2026-02-27T00:00:00Z")
            Instant startDate,

            @Parameter(description = "조회 종료 일시(ISO-8601)", example = "2026-03-03T23:59:59Z")
            Instant endDate,

            @Parameter(description = "고객 ID", example = "100")
            Long customerId,

            @Parameter(description = "상담사 ID", example = "200")
            Long agentId,

            @Parameter(description = "상담 상태", example = "WAITING")
            ConsultationStatus status
    );

    @Operation(summary = "상담 상세 조회")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @Parameter(description = "상담 ID", example = "14")
            Long consultationId
    );

    @Operation(summary = "대기 상담 목록 조회")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<List<WaitingConsultationResponseDto>> getWaitingConsultations(
            @Parameter(description = "조회 개수", example = "20")
            int limit
    );

    @Operation(summary = "대기 상담 수 조회")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<WaitingQueueCountResponseDto> getWaitingQueueCount();

    @Operation(summary = "대기열에서 상담 제거")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<WaitingQueueRemoveResponseDto> removeWaitingConsultation(
            @Parameter(description = "대기열에서 제거할 상담 ID", example = "14")
            Long consultationId
    );

    @Operation(summary = "가장 오래 기다린 상담 자동 매칭")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<AssignResponseDto> matchOldest();
}