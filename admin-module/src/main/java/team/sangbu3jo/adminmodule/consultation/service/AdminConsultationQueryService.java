package team.sangbu3jo.adminmodule.consultation.service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationListResponseDto;
import team.sangbu3jo.adminmodule.consultation.enums.ConsultationTabType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.customer.domain.Customer;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminConsultationQueryService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationRecordRepository consultationRecordRepository;
    private final CustomerRepository customerRepository;

    public List<AdminConsultationListResponseDto> search(
            ConsultationTabType tab,
            Long loginUserId,
            String keyword,
            Instant startDate,
            Instant endDate
    ) {
        List<Consultation> consultations =
                consultationRepository.search(null, null, null, startDate, endDate);

        return consultations.stream()
                .filter(c -> matchesTab(tab, c, loginUserId))
                .filter(c -> matchesKeyword(c, keyword))
                .map(this::toDto)
                .toList();
    }

    private boolean matchesTab(ConsultationTabType tab, Consultation consultation, Long loginUserId) {
        return switch (tab) {
            case ALL -> true;

            case MY -> {
                if (loginUserId == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MY 탭은 X-USER-ID 헤더가 필요합니다.");
                }
                yield Objects.equals(consultation.getAgentId(), loginUserId);
            }

            case RECONSULT -> consultation.getParentConsultationId() != null;

            case RECORD_PENDING -> consultation.getStatusCode() == ConsultationStatus.DONE
                    && consultationRecordRepository.findByConsultationId(consultation.getConsultationId()).isEmpty();
        };
    }

    private boolean matchesKeyword(Consultation consultation, String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return true;
        }

        String normalizedKeyword = keyword.trim().toLowerCase(Locale.ROOT);

        String consultationIdText = String.valueOf(consultation.getConsultationId());

        Customer customer = customerRepository.findById(consultation.getCustomerId()).orElse(null);
        String customerName = customer != null && customer.getName() != null
                ? customer.getName().toLowerCase(Locale.ROOT)
                : "";

        ConsultationRecord record = consultationRecordRepository
                .findByConsultationId(consultation.getConsultationId())
                .orElse(null);

        String summaryText = record != null && record.getSummaryText() != null
                ? record.getSummaryText().toLowerCase(Locale.ROOT)
                : "";

        return consultationIdText.contains(normalizedKeyword)
                || customerName.contains(normalizedKeyword)
                || summaryText.contains(normalizedKeyword);
    }

    private AdminConsultationListResponseDto toDto(Consultation consultation) {
        Customer customer = customerRepository.findById(consultation.getCustomerId()).orElse(null);
        ConsultationRecord record = consultationRecordRepository
                .findByConsultationId(consultation.getConsultationId())
                .orElse(null);

        return AdminConsultationListResponseDto.builder()
                .consultationId(consultation.getConsultationId())
                .customerName(customer != null ? customer.getName() : null)
                .consultationCategory(
                        consultation.getProductLineCode() != null
                                ? consultation.getProductLineCode().name()
                                : null
                )
                .summaryText(record != null ? record.getSummaryText() : null)
                .agentId(consultation.getAgentId())
                .statusCode(consultation.getStatusCode())
                .startedAt(consultation.getStartedAt())
                .endedAt(consultation.getEndedAt())
                .build();
    }
}