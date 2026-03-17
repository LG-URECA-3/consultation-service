package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseCommandService {

    private final ConsultationRepository consultationRepository;
    private final KnowledgeBaseRepository knowledgeBaseRepository;

    @Transactional
    public KnowledgeBaseFeedbackResponseDto increaseHitCounts(
            Long consultationId,
            KnowledgeBaseFeedbackRequestDto request
    ) {
        if (!consultationRepository.existsById(consultationId)) {
            throw new ApiException(ErrorCode.CONSULTATION_NOT_FOUND);
        }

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

        return new KnowledgeBaseFeedbackResponseDto(
                consultationId,
                kbIds,
                kbIds.size()
        );
    }
}