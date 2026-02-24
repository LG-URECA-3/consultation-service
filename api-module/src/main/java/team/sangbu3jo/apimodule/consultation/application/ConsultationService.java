package team.sangbu3jo.apimodule.consultation.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.apimodule.consultation.api.AssignResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

import java.time.Instant;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ConsultationService {

    private final ConsultationRepository consultationRepository;

    /**
     * WAITING 상태의 상담을 현재 상담사가 선점(assign)한다.
     * 동시 수락 방지를 위해 "조건부 update"로 1명만 성공하도록 한다.
     */
    @Transactional
    public AssignResponseDto assign(Long consultationId, Long loginUserId) {
        Instant now = Instant.now();

        // affected row = 1이면 선점 성공, 0이면 실패(이미 선점됐거나 상태가 다름)
        int updated = consultationRepository.assignIfWaiting(
                consultationId,
                loginUserId,
                now,
                ConsultationStatus.WAITING,
                ConsultationStatus.IN_PROGRESS
        );

        if (updated == 0) {
            Consultation c = consultationRepository.findById(consultationId)
                    .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

            throw new ApiException(
                    ErrorCode.CONSULTATION_ALREADY_ASSIGNED,
                    Map.of(
                            "currentStatus", c.getStatusCode().name(),
                            "agentId", c.getAgentId()
                    )
            );
        }

        Consultation c = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        return AssignResponseDto.from(c);
    }
}