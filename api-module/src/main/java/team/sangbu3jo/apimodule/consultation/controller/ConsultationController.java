package team.sangbu3jo.apimodule.consultation.controller;

import java.time.Instant;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.dto.AssignResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CompleteConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationDetailResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.ConsultationListResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.CreateConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingConsultationResponseDto;
import team.sangbu3jo.apimodule.consultation.dto.WaitingQueueCountResponseDto;
import team.sangbu3jo.apimodule.consultation.service.ConsultationService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@Tag(name = "Consultation", description = "상담 관리 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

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
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "요청 값 검증 실패",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "필수값 누락",
                                    value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "COMMON_400",
                                                "message": "요청 값이 올바르지 않습니다.",
                                                "details": {}
                                              }
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "인증 실패",
                                    value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "AUTH_401",
                                                "message": "인증이 필요합니다.",
                                                "details": {}
                                              }
                                            }
                                            """
                            )
                    )
            )
    })
    @PostMapping
    public ApiResponse<CreateConsultationResponseDto> create(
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
            @RequestBody CreateConsultationRequestDto request
    ) {
        return ApiResponse.ok(consultationService.create(request));
    }

    @Operation(
            summary = "상담 배정",
            description = """
                    WAITING 상태의 상담을 현재 상담사에게 배정합니다.
                    현재 구현은 테스트용으로 X-USER-ID 헤더를 사용합니다.
                    추후 JWT 인증 기반 사용자 식별 방식으로 대체 예정입니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 배정 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "배정 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 11,
                                                "status": "IN_PROGRESS",
                                                "agentId": 1,
                                                "startedAt": "2026-03-03T02:13:21Z",
                                                "version": 0
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "상담을 찾을 수 없음"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "이미 배정되었거나 WAITING 상태가 아님",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "이미 배정됨",
                                    value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "CONSULTATION_ALREADY_ASSIGNED",
                                                "message": "이미 배정된 상담입니다.",
                                                "details": {
                                                  "currentStatus": "IN_PROGRESS",
                                                  "agentId": 3
                                                }
                                              }
                                            }
                                            """
                            )
                    )
            )
    })
    @PostMapping("/{consultationId}/assign")
    public ApiResponse<AssignResponseDto> assign(
            @Parameter(description = "배정할 상담 ID", example = "11")
            @PathVariable("consultationId") Long consultationId,

            @Parameter(
                    description = "테스트용 상담사 ID 헤더. 현재 임시 구현에서 사용",
                    example = "1"
            )
            @RequestHeader(name = "X-USER-ID") Long userId
    ) {
        return ApiResponse.ok(consultationService.assign(consultationId, userId));
    }

    @Operation(
            summary = "상담 완료",
            description = """
                    IN_PROGRESS 상태의 상담을 DONE으로 완료 처리합니다.
                    - 완료 처리 성공 시 오늘 날짜(KST) 기준 완료 건수가 1 증가합니다.
                    - 같은 상담을 중복 완료 호출해도(IN_PROGRESS가 아니면) 카운트는 증가하지 않습니다.
                    - 카운터는 자정(다음날 00:00) 기준으로 자동 초기화됩니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 완료 처리 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 완료 처리 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "todayDoneCount": 3
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "상담 상태가 IN_PROGRESS가 아니어서 완료 불가"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "상담을 찾을 수 없음"
            )
    })
    @PostMapping("/{consultationId}/complete")
    public ApiResponse<CompleteConsultationResponseDto> complete(
            @Parameter(description = "완료 처리할 상담 ID", example = "14")
            @PathVariable Long consultationId
    ) {
        long todayDoneCount = consultationService.complete(consultationId);
        return ApiResponse.ok(new CompleteConsultationResponseDto(todayDoneCount));
    }

    @Operation(
            summary = "상담 목록 조회",
            description = """
                    상담 목록을 조회합니다.
                    조건 없이 호출하면 전체 상담 목록을 조회합니다.
                    startDate/endDate는 startedAt 기준으로 필터링됩니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 목록 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 목록 조회 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": [
                                                {
                                                  "consultationId": 15,
                                                  "customerId": 101,
                                                  "agentId": null,
                                                  "channelCode": "CALL",
                                                  "productLineCode": "MOBILE",
                                                  "statusCode": "WAITING",
                                                  "summaryText": null,
                                                  "startedAt": null,
                                                  "endedAt": null,
                                                  "summaryStatus": "PENDING",
                                                  "embeddingStatus": null
                                                },
                                                {
                                                  "consultationId": 14,
                                                  "customerId": 100,
                                                  "agentId": 200,
                                                  "channelCode": "CHAT",
                                                  "productLineCode": "MOBILE",
                                                  "statusCode": "DONE",
                                                  "summaryText": "요금제 변경 문의 요약",
                                                  "startedAt": "2026-03-03T00:54:57Z",
                                                  "endedAt": "2026-03-03T00:54:57Z",
                                                  "summaryStatus": "DONE",
                                                  "embeddingStatus": null
                                                }
                                              ],
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping
    public ApiResponse<List<ConsultationListResponseDto>> getConsultations(
            @Parameter(description = "조회 시작 일시(ISO-8601)", example = "2026-02-27T00:00:00Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,

            @Parameter(description = "조회 종료 일시(ISO-8601)", example = "2026-03-03T23:59:59Z")
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,

            @Parameter(description = "고객 ID", example = "100")
            @RequestParam(required = false) Long customerId,

            @Parameter(description = "상담사 ID", example = "200")
            @RequestParam(required = false) Long agentId,

            @Parameter(description = "상담 상태", example = "WAITING")
            @RequestParam(required = false) ConsultationStatus status
    ) {
        return ApiResponse.ok(
                consultationService.getConsultations(startDate, endDate, customerId, agentId, status)
        );
    }

    @Operation(
            summary = "상담 상세 조회",
            description = "상담 기본 정보, 메시지 목록, 요약 정보 등을 함께 조회합니다."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 상세 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 상세 조회 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 14,
                                                "customerId": 100,
                                                "agentId": 200,
                                                "channelCode": "CHAT",
                                                "productLineCode": "MOBILE",
                                                "statusCode": "DONE",
                                                "startedAt": "2026-03-03T00:54:57Z",
                                                "endedAt": "2026-03-03T00:54:57Z",
                                                "summaryText": "요금제 변경 문의 요약",
                                                "customerRequest": "요금제를 바꾸고 싶어요",
                                                "agentAction": "가능한 요금제 안내",
                                                "messages": [
                                                  {
                                                    "senderType": "CUSTOMER",
                                                    "content": "요금제 변경 가능할까요?",
                                                    "messageSeq": 1,
                                                    "sentAt": "2026-03-03T00:54:57Z"
                                                  },
                                                  {
                                                    "senderType": "AGENT",
                                                    "content": "네, 가능합니다. 몇 가지 안내드릴게요.",
                                                    "messageSeq": 2,
                                                    "sentAt": "2026-03-03T00:54:57Z"
                                                  }
                                                ],
                                                "summaryStatus": "DONE",
                                                "embeddingStatus": null
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "상담을 찾을 수 없음"
            )
    })
    @GetMapping("/{consultationId}")
    public ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @Parameter(description = "상담 ID", example = "14")
            @PathVariable Long consultationId
    ) {
        return ApiResponse.ok(
                consultationService.getConsultationDetail(consultationId)
        );
    }

    @Operation(
            summary = "대기 상담 목록 조회",
            description = "현재 Redis 대기열에 들어있는 상담 목록을 조회합니다."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "대기 상담 목록 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "대기 상담 목록 조회 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": [
                                                {
                                                  "consultationId": 15,
                                                  "customerId": 101,
                                                  "agentId": null,
                                                  "channelCode": "CALL",
                                                  "productLineCode": "MOBILE",
                                                  "statusCode": "WAITING",
                                                  "priorityCode": "MID",
                                                  "createdAt": "2026-03-03T02:13:21Z"
                                                }
                                              ],
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/waiting")
    public ApiResponse<List<WaitingConsultationResponseDto>> getWaitingConsultations(
            @Parameter(description = "최대 조회 개수", example = "20")
            @RequestParam(defaultValue = "20") int limit
    ) {
        return ApiResponse.ok(consultationService.getWaitingConsultations(limit));
    }

    @Operation(
            summary = "대기 상담 수 조회",
            description = "현재 Redis 대기열에 적재된 상담 건수를 조회합니다."
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "대기 상담 수 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "대기 상담 수 조회 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "waitingCount": 1
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 필요"
            )
    })
    @GetMapping("/waiting/count")
    public ApiResponse<WaitingQueueCountResponseDto> getWaitingQueueCount() {
        return ApiResponse.ok(consultationService.getWaitingQueueCount());
    }
}