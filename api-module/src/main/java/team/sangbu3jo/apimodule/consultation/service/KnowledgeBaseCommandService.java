package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackRequestDto;
import team.sangbu3jo.apimodule.consultation.dto.KnowledgeBaseFeedbackResponseDto;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class KnowledgeBaseCommandService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationCacheService consultationCacheService;

    public KnowledgeBaseFeedbackResponseDto saveFaqFeedback(
            Long consultationId,
            KnowledgeBaseFeedbackRequestDto request
    ) {
        consultationRepository.findById(consultationId)
                .orElseThrow(() -> new ApiException(ErrorCode.CONSULTATION_NOT_FOUND));

        if (request == null || request.faqs() == null || request.faqs().isEmpty()) {
            throw new ApiException(ErrorCode.INVALID_REQUEST);
        }

        List<ConsultationContextCacheDto.FaqDto> faqDtos = request.faqs().stream()
                .filter(f -> f != null && f.liked() != null)
                .map(f -> new ConsultationContextCacheDto.FaqDto(
                        null, null, f.question(), f.answer(), f.liked()
                ))
                .toList();

        try {
            consultationCacheService.updateFaqList(consultationId, faqDtos, null, null);
        } catch (Exception e) {
            log.warn("Failed to update faq list in cache. consultationId={}", consultationId, e);
        }

        return new KnowledgeBaseFeedbackResponseDto(consultationId, List.of(), faqDtos.size());
    }
}