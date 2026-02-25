package team.sangbu3jo.apimodule.support.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    
    INVALID_REQUEST(400, "INVALID_REQUEST", "요청 값이 올바르지 않습니다."),
  
    CONSULTATION_NOT_FOUND(404, "CONSULTATION_NOT_FOUND", "상담을 찾을 수 없습니다."),
    CONSULTATION_ALREADY_ASSIGNED(409, "CONSULTATION_ALREADY_ASSIGNED", "이미 다른 상담사가 수락했습니다.");
  

    private final int httpStatus;
    private final String code;
    private final String message;
}