package team.sangbu3jo.apimodule.consultation.application;

import java.time.Instant;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.api.AssignResponseDto;
import team.sangbu3jo.apimodule.consultation.api.CreateConsultationRequestDto;
import team.sangbu3jo.apimodule.consultation.api.CreateConsultationResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;
<<<<<<< HEAD
=======
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
>>>>>>> develop
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Service
@RequiredArgsConstructor
public class ConsultationService {

  private final ConsultationRepository consultationRepository;
  private final ConsultationMessageRepository consultationMessageRepository;

  /**
   * 상담 접수 생성:
   * - consultations에 WAITING으로 생성
   * - initialMessage가 있으면 consultation_messages에 seq=1로 저장
   */
  @Transactional
  public CreateConsultationResponseDto create(CreateConsultationRequestDto req) {
      validateCreate(req);

      Instant now = Instant.now();

      Priority priority = (req.getPriority() == null) ? Priority.MID : req.getPriority();

      Consultation consultation = Consultation.builder()
              .customerId(req.getCustomerId())
              .agentId(null)
              .channelCode(req.getChannel())
              .productLineCode(req.getProductLineCode())
              .issueTypeId(req.getIssueTypeId())
              .statusCode(ConsultationStatus.WAITING)
              .finalResultCode(null)
              .priorityCode(priority)
              .parentConsultationId(null)
              .startedAt(null)
              .endedAt(null)
              .viewCount(0)
              // version/createdAt/updatedAt은 DB default가 있으니 null로 둬도 됨
              .build();

      Consultation saved = consultationRepository.save(consultation);

      // 초기 메시지 저장 (있으면)
      if (req.getInitialMessage() != null && !req.getInitialMessage().isBlank()) {
          int nextSeq = consultationMessageRepository.findMaxSeq(saved.getConsultationId()) + 1;

          ConsultationMessage msg = ConsultationMessage.builder()
                  .consultationId(saved.getConsultationId())
                  .senderType(SenderType.CUSTOMER)
                  .content(req.getInitialMessage().trim())
                  .messageSeq(nextSeq)
                  .sentAt(now)
                  .build();

          consultationMessageRepository.save(msg);
      }

      // createdAt은 DB default now()라 엔티티에 바로 안 잡힐 수 있음
      // 필요하면 saved를 refresh 하거나, 응답에서는 now로 내려도 됨
      return new CreateConsultationResponseDto(
              saved.getConsultationId(),
              saved.getStatusCode().name(),
              now
      );
  }

  private void validateCreate(CreateConsultationRequestDto req) {
      if (req == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
      if (req.getCustomerId() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
      if (req.getChannel() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);
      if (req.getProductLineCode() == null) throw new ApiException(ErrorCode.INVALID_REQUEST);

      // TODO(선택): 고객 존재 여부 검증 (customers 엔티티/리포지토리 생기면 추가)
  }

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