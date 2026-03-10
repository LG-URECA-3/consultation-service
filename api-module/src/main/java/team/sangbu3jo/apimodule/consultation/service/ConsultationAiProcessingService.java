package team.sangbu3jo.apimodule.consultation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import team.sangbu3jo.coremodule.consultation.domain.AiProcessingStatus;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationAiProcessing;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationAiProcessingRepository;

@Service
@RequiredArgsConstructor
public class ConsultationAiProcessingService {

    private final ConsultationAiProcessingRepository consultationAiProcessingRepository;

    public void markPending(Long consultationId) {
        ConsultationAiProcessing aiProcessing = consultationAiProcessingRepository.findById(consultationId)
                .orElseGet(() -> ConsultationAiProcessing.builder()
                        .consultationId(consultationId)
                        .processingStatus(AiProcessingStatus.PENDING)
                        .retryCount(0)
                        .build());

        aiProcessing.markPending();
        consultationAiProcessingRepository.save(aiProcessing);
    }
}