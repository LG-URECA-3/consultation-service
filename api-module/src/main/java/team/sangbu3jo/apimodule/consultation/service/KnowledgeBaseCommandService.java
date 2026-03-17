package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseCommandService {

    private final ConsultationRepository consultationRepository;
    private final KnowledgeBaseRepository knowledgeBaseRepository;
    private final ConsultationCacheService consultationCacheService;

    @Transactional
    public KnowledgeBaseFeedbackResponseDto increaseHitCounts(
            Long consultationId,
            KnowledgeBaseFeedbackRequestDto request
    ) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        if (request == null || request.kbIds() == null || request.kbIds().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        List<Long> kbIds = request.kbIds().stream()
                .filter(java.util.Objects::nonNull)
                .distinct()
                .toList();

        if (kbIds.isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        for (Long kbId : kbIds) {
            knowledgeBaseRepository.incrementHitCount(kbId);
        }

        try {
            consultationCacheService.warmUpConsultationContext(
                    consultationId,
                    consultation.getCustomerId()
            );
        } catch (Exception e) {
            log.warn("Failed to warm consultation cache after faq feedback. consultationId={}", consultationId, e);
        }

        return new KnowledgeBaseFeedbackResponseDto(
                consultationId,
                kbIds,
                kbIds.size()
        );
    }
}