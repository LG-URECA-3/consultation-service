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
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.apimodule.consultation.dto.*;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;

@Tag(name = "Consultation", description = "상담 관리 API")
public interface ConsultationApiDocs {

    @Operation(
            summary = "상담 생성",
            description = """
                고객의 상담 요청을 생성합니다.
                - 고객 이름(customerName)과 연락처(phone)로 고객을 식별합니다.
                - 새 상담은 WAITING 상태로 저장됩니다.
                - initialMessage가 있으면 첫 상담 메시지도 함께 저장됩니다.
                - 커밋 이후 대기열 등록 및 후처리는 이벤트로 처리됩니다.
                """
    )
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
                                          "customerName": "이영희",
                                          "phone": "010-1234-5001",
                                          "channel": "CHAT",
                                          "productLineCode": "MOBILE",
                                          "issueTypeId": 1,
                                          "priority": "MID",
                                          "initialMessage": "기기변경 상담 신청합니다."
                                        }
                                        """
                            )
                    )
            )
            CreateConsultationRequestDto request
    );

    @Operation(
            summary = "상담 배정(수동)",
            description = """
                    특정 상담을 현재 로그인한 상담사에게 배정합니다.
                    - WAITING 상태인 상담만 배정할 수 있습니다.
                    - 배정 성공 시 상태는 IN_PROGRESS로 변경됩니다.
                    - 배정이 완료되면 대기열 및 캐시 데이터도 함께 정리됩니다.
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
                                    name = "상담 배정 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 11,
                                                "agentId": 2001,
                                                "statusCode": "IN_PROGRESS",
                                                "startedAt": "2026-03-10T01:20:00Z"
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<AssignResponseDto> assign(
            @Parameter(description = "배정할 상담 ID", example = "11")
            Long consultationId
    );

    @Operation(
            summary = "상담 목록 조회",
            description = """
                    상담 목록을 조건별로 조회합니다.
                    - 기간(startDate, endDate), 고객 ID, 상담사 ID, 상태로 필터링할 수 있습니다.
                    - 조건이 없으면 전체 상담 목록을 최신순으로 조회합니다.
                    """
    )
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

    @Operation(
            summary = "상담 상세 조회",
            description = """
                    상담 상세 정보를 조회합니다.
                    - 상담 기본 정보
                    - 상담 메시지 목록
                    - 요약(summary), 고객 요청, 상담사 조치 내용
                    을 함께 반환합니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<ConsultationDetailResponseDto> getConsultationDetail(
            @Parameter(description = "상담 ID", example = "14")
            Long consultationId
    );

    @Operation(
            summary = "대기 상담 목록 조회",
            description = """
                    현재 대기열에 있는 상담 목록을 조회합니다.
                    - Redis 대기열 순서를 기준으로 조회합니다.
                    - 캐시 정보가 있으면 고객명/초기문의 등을 함께 반환합니다.
                    - DB 상태가 WAITING이 아닌 상담은 조회 과정에서 대기열에서 정리될 수 있습니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<List<WaitingConsultationResponseDto>> getWaitingConsultations(
            @Parameter(description = "조회 개수", example = "20")
            int limit
    );

    @Operation(
            summary = "대기 상담 수 조회",
            description = """
                    현재 Redis 대기열에 쌓여 있는 상담 건수를 조회합니다.
                    """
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
                                                "count": 7
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<WaitingQueueCountResponseDto> getWaitingQueueCount();

    @Operation(
            summary = "대기열에서 상담 제거",
            description = """
                    대기열에서 상담을 제거합니다.
                    - Redis waiting queue에서 제거됩니다.
                    - DB에서는 상담 상태가 WAITING -> CANCELED 로 변경됩니다.
                    - 이미 WAITING 상태가 아니면 제거할 수 없습니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<WaitingQueueRemoveResponseDto> removeWaitingConsultation(
            @Parameter(description = "대기열에서 제거할 상담 ID", example = "14")
            Long consultationId
    );

    @Operation(
            summary = "가장 오래 기다린 상담 자동 매칭",
            description = """
                    현재 대기열에서 가장 오래 기다린 상담 1건을 조회하여
                    매칭 팝업에 보여줄 정보를 반환합니다.
                    - 실제 배정(assign)까지 수행하지는 않습니다.
                    - customerName, initialMessage, meta 정보가 함께 반환됩니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "자동 매칭 후보 조회 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "자동 매칭 후보 조회 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 21,
                                                "customerName": "김민수",
                                                "initialMessage": "인터넷이 자꾸 끊겨요.",
                                                "meta": {
                                                  "channelCode": "CHAT",
                                                  "productLineCode": "INTERNET",
                                                  "priorityCode": "HIGH",
                                                  "createdAt": "2026-03-10T00:55:00Z",
                                                  "issueTypeId": 3
                                                }
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<MatchOldestResponseDto> matchOldest();

    @Operation(
            summary = "상담 메시지 전송",
            description = """
                    상담 중 메시지를 전송합니다.
                    - senderType: AGENT 또는 CUSTOMER (SYSTEM은 불가)
                    - AGENT: 상담 상태가 IN_PROGRESS일 때만 가능
                    - CUSTOMER: 상담 상태가 DONE, CANCELED가 아니면 가능
                    - senderType을 생략하면 AGENT로 처리됩니다.
                    """
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "메시지 전송 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "메시지 전송 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 10,
                                                "messageId": 3,
                                                "senderType": "AGENT",
                                                "content": "안녕하세요, 무엇을 도와드릴까요?",
                                                "messageSeq": 3,
                                                "sentAt": "2026-03-18T01:00:00Z"
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 (빈 내용, 상태 불일치 등)",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    value = """
                                            {
                                              "success": false,
                                              "data": null,
                                              "error": {
                                                "code": "INVALID_REQUEST",
                                                "message": "요청 값이 올바르지 않습니다.",
                                                "details": {}
                                              }
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<SendConsultationMessageResponseDto> sendConsultationMessage(
            @Parameter(description = "상담 ID", example = "10")
            Long consultationId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "메시지 전송 요청",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(
                                            name = "상담사 메시지",
                                            value = """
                                                    {
                                                      "content": "안녕하세요, 무엇을 도와드릴까요?",
                                                      "senderType": "AGENT"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "고객 메시지",
                                            value = """
                                                    {
                                                      "content": "요금제 변경 문의드립니다.",
                                                      "senderType": "CUSTOMER"
                                                    }
                                                    """
                                    )
                            }
                    )
            )
            SendConsultationMessageRequest request
    );

    @Operation(
            summary = "상담 종료",
            description = """
                    진행 중인 상담을 종료합니다.
                    - IN_PROGRESS 상태인 상담만 종료할 수 있습니다.
                    - 종료 시 finalResultCode와 endedAt이 저장됩니다.
                    - 상담 종료 후 AI 후처리 상태를 PENDING으로 표시하고,
                      outbox 이벤트를 저장하여 후속 비동기 처리로 연결합니다.
                    - 오늘 처리 건수(todayDoneCount)도 함께 반환합니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "상담 종료 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "상담 종료 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 21,
                                                "statusCode": "DONE",
                                                "finalResultCode": "DONE",
                                                "endedAt": "2026-03-10T02:10:15Z",
                                                "todayDoneCount": 5
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<EndConsultationResponseDto> endConsultation(
            @Parameter(description = "종료할 상담 ID", example = "21")
            Long consultationId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "상담 종료 요청 정보. finalResultCode가 없으면 기본값이 적용됩니다.",
                    required = false,
                    content = @Content(
                            mediaType = "application/json",
                            examples = {
                                    @ExampleObject(
                                            name = "상담 종료 요청",
                                            value = """
                                                    {
                                                      "finalResultCode": "DONE"
                                                    }
                                                    """
                                    ),
                                    @ExampleObject(
                                            name = "상담 종료 요청 바디 없음",
                                            value = "{}"
                                    )
                            }
                    )
            )
            EndConsultationRequest request
    );

    @Operation(summary = "상담 컨텍스트 조회", description = "캐시에서 상담 컨텍스트(고객 정보, 최근 상담 이력, FAQ 등)를 조회합니다.")
    @SecurityRequirement(name = "bearerAuth")
    ApiResponse<ConsultationContextCacheDto> getConsultationContext(
            @Parameter(description = "상담 ID") Long consultationId
    );

    @Operation(
            summary = "FAQ 좋아요 피드백 반영",
            description = """
                    상담 과정에서 고객이 좋아요를 누른 FAQ들의 hit_count를 증가시킵니다.
                    - 여러 개의 kbId를 한 번에 받을 수 있습니다.
                    - 전달된 kbId 각각에 대해 knowledge_base.hit_count가 1씩 증가합니다.
                    - 상담 맥락 API이므로 consultationId path를 사용합니다.
                    """
    )
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "FAQ 좋아요 반영 성공",
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "FAQ 좋아요 반영 성공",
                                    value = """
                                            {
                                              "success": true,
                                              "data": {
                                                "consultationId": 21,
                                                "updatedKbIds": [3, 5, 8],
                                                "updatedCount": 3
                                              },
                                              "error": null
                                            }
                                            """
                            )
                    )
            )
    })
    ApiResponse<KnowledgeBaseFeedbackResponseDto> submitFaqFeedback(
            @Parameter(description = "상담 ID", example = "21")
            Long consultationId,

            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "좋아요 처리할 FAQ kbId 목록",
                    required = true,
                    content = @Content(
                            mediaType = "application/json",
                            examples = @ExampleObject(
                                    name = "FAQ 좋아요 요청",
                                    value = """
                                            {
                                              "kbIds": [3, 5, 8]
                                            }
                                            """
                            )
                    )
            )
            KnowledgeBaseFeedbackRequestDto request
    );
}