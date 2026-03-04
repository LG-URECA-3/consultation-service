package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RecentConsultationQueryService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationRecordRepository consultationRecordRepository;

    public List<ConsultationContextCacheDto.RecentConsultationDto> getRecentConsultations(Long customerId) {
        List<Consultation> consultations =
                consultationRepository.findTop5ByCustomerIdOrderByEndedAtDescConsultationIdDesc(customerId);

        return consultations.stream()
                .map(c -> {
                    ConsultationRecord record = consultationRecordRepository
                            .findByConsultationId(c.getConsultationId())
                            .orElse(null);

                    return new ConsultationContextCacheDto.RecentConsultationDto(
                            c.getConsultationId(),
                            c.getStatusCode() != null ? c.getStatusCode().name() : null,
                            c.getChannelCode() != null ? c.getChannelCode().name() : null,
                            c.getProductLineCode() != null ? c.getProductLineCode().name() : null,
                            record != null ? record.getSummaryText() : null,
                            c.getEndedAt()
                    );
                })
                .toList();
    }
}