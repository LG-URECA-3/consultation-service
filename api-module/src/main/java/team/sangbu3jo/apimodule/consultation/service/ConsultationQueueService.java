package team.sangbu3jo.apimodule.consultation.service;

import org.springframework.stereotype.Service;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ConsultationQueueService {

    public void enqueueWaitingConsultation(Long consultationId) {
        // TODO:
        // Redis List / Sorted Set / Stream 중 선택
        // 예: waiting:consultations 큐에 consultationId push

        log.info("Enqueued waiting consultation. consultationId={}", consultationId);
    }
}