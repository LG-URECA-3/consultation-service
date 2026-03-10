package team.sangbu3jo.workermodule.ai.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationAiProcessing;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationAiProcessingRepository;

@Service
@RequiredArgsConstructor
public class ConsultationAiProcessingWorkerService {

    private final ConsultationAiProcessingRepository consultationAiProcessingRepository;

    @Transactional
    public void markProcessing(Long consultationId) {
        ConsultationAiProcessing aiProcessing = consultationAiProcessingRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("AI 처리 상태가 존재하지 않습니다. consultationId=" + consultationId));

        aiProcessing.markProcessing();
        consultationAiProcessingRepository.save(aiProcessing);
    }

    @Transactional
    public void markCompleted(Long consultationId) {
        ConsultationAiProcessing aiProcessing = consultationAiProcessingRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("AI 처리 상태가 존재하지 않습니다. consultationId=" + consultationId));

        aiProcessing.markCompleted();
        consultationAiProcessingRepository.save(aiProcessing);
    }

    @Transactional
    public void markFailed(Long consultationId, String errorMessage) {
        ConsultationAiProcessing aiProcessing = consultationAiProcessingRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("AI 처리 상태가 존재하지 않습니다. consultationId=" + consultationId));

        aiProcessing.markFailed(errorMessage);
        consultationAiProcessingRepository.save(aiProcessing);
    }

    @Transactional(readOnly = true)
    public boolean isCompleted(Long consultationId) {
        return consultationAiProcessingRepository.findById(consultationId)
                .map(ConsultationAiProcessing::isCompleted)
                .orElse(false);
    }
}