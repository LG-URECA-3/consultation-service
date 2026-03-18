package team.sangbu3jo.apimodule.support.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
@Schema(description = "공통 에러 응답")
public enum ErrorCode {

    INVALID_REQUEST(400, "INVALID_REQUEST", "요청 값이 올바르지 않습니다."),

    CONSULTATION_NOT_FOUND(404, "CONSULTATION_NOT_FOUND", "상담을 찾을 수 없습니다."),
    CONSULTATION_ALREADY_ASSIGNED(409, "CONSULTATION_ALREADY_ASSIGNED", "이미 다른 상담사가 수락했습니다."),
    CONSULTATION_END_FORBIDDEN(403, "CONSULTATION_END_FORBIDDEN", "해당 상담을 종료할 권한이 없습니다."),
    CUSTOMER_NOT_FOUND(404, "CUSTOMER_NOT_FOUND", "고객을 찾을 수 없습니다."),

    AUTH_INVALID_GOOGLE_TOKEN(401, "AUTH_001", "유효하지 않은 Google ID Token입니다."),
    AUTH_GOOGLE_EMAIL_NOT_VERIFIED(401, "AUTH_002", "이메일 인증이 완료되지 않은 구글 계정입니다."),
    AUTH_USER_NOT_REGISTERED(403, "AUTH_003", "등록되지 않은 사용자입니다."),

    AUTH_INVALID_ACCESS_TOKEN(401, "AUTH_004", "유효하지 않은 Access Token입니다."),
    AUTH_EXPIRED_ACCESS_TOKEN(401, "AUTH_005", "Access Token이 만료되었습니다."),
    AUTH_INVALID_REFRESH_TOKEN(401, "AUTH_006", "유효하지 않은 Refresh Token입니다."),
    AUTH_EXPIRED_REFRESH_TOKEN(401, "AUTH_007", "Refresh Token이 만료되었습니다."),
    AUTH_UNAUTHORIZED(401, "AUTH_008", "인증이 필요합니다."),

    NO_WAITING_CONSULTATION(404, "CONSULT_404", "대기 중인 상담이 없습니다."),
    NO_ASSIGNABLE_CONSULTATION(409, "CONSULT_409", "배정 가능한 상담을 찾지 못했습니다. 다시 시도해주세요."),
    CONSULTATION_ALREADY_WAITING(409, "CONSULT_DUPLICATE", "이미 대기 중인 상담이 있습니다."),
    CONSULTATION_ALREADY_IN_PROGRESS(409, "CONSULT_DUPLICATE_IN_PROGRESS", "이미 진행 중인 상담이 있습니다.");

    private final int httpStatus;
    private final String code;
    private final String message;
}