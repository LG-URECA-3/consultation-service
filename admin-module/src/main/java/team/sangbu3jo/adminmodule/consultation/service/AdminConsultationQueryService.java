package team.sangbu3jo.adminmodule.consultation.service;

import java.time.Instant;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationListResponseDto;
import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationPageResponseDto;
import team.sangbu3jo.adminmodule.consultation.enums.ConsultationTabType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.repository.AdminConsultationListRowView;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminConsultationQueryService {

    private final ConsultationRepository consultationRepository;

    public AdminConsultationPageResponseDto search(
            ConsultationTabType tab,
            Long loginUserId,
            String keyword,
            Instant startDate,
            Instant endDate,
            Pageable pageable
    ) {
        Page<AdminConsultationListRowView> page =
                consultationRepository.searchAdminConsultations(normalizeKeyword(keyword), startDate, endDate, pageable);

        var filteredContent = page.getContent().stream()
                .filter(row -> matchesTab(tab, row, loginUserId))
                .map(this::toDto)
                .toList();

        return AdminConsultationPageResponseDto.builder()
                .content(filteredContent)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .build();
    }

    private boolean matchesTab(ConsultationTabType tab, AdminConsultationListRowView row, Long loginUserId) {
        return switch (tab) {
            case ALL -> true;

            case MY -> {
                if (loginUserId == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "MY 탭은 X-USER-ID 헤더가 필요합니다.");
                }
                yield Objects.equals(row.getAgentId(), loginUserId);
            }

            case RECONSULT -> row.getParentConsultationId() != null;

            case RECORD_PENDING ->
                    row.getStatusCode() == ConsultationStatus.DONE
                            && Boolean.FALSE.equals(row.getRecordExists());
        };
    }

    private AdminConsultationListResponseDto toDto(AdminConsultationListRowView row) {
        return AdminConsultationListResponseDto.builder()
                .consultationId(row.getConsultationId())
                .customerName(row.getCustomerName())
                .consultationCategory(row.getConsultationCategory())
                .summaryText(row.getSummaryText())
                .agentId(row.getAgentId())
                .statusCode(row.getStatusCode())
                .startedAt(row.getStartedAt())
                .endedAt(row.getEndedAt())
                .build();
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }
}