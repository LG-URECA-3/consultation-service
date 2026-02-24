package team.sangbu3jo.apimodule.consultation.api;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.application.ConsultationService;
import team.sangbu3jo.apimodule.support.api.ApiResponse;
import team.sangbu3jo.apimodule.support.security.SecurityUtils;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/consultations")
public class ConsultationController {

    private final ConsultationService consultationService;

//  상담 수락(배정): WAITING인 상담을 현재 상담사가 선점한다.
//  동시 수락 방지를 위해 1명만 성공(200), 나머지는 409를 반환한다.
    @PostMapping("/{consultationId}/assign")
    public ApiResponse<AssignResponseDto> assign(@PathVariable Long consultationId) {
        Long loginUserId = SecurityUtils.currentUserId(); // JWT 인증 방식에 맞게 추후 교체
        AssignResponseDto response = consultationService.assign(consultationId, loginUserId);
        return ApiResponse.ok(response);
    }
}