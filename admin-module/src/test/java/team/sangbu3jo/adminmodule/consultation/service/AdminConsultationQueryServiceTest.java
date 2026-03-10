package team.sangbu3jo.adminmodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationListResponseDto;
import team.sangbu3jo.adminmodule.consultation.enums.ConsultationTabType;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.repository.AdminConsultationListRowView;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@ExtendWith(MockitoExtension.class)
class AdminConsultationQueryServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @InjectMocks
    private AdminConsultationQueryService adminConsultationQueryService;

    private AdminConsultationListRowView myConsultation;
    private AdminConsultationListRowView reconsultation;
    private AdminConsultationListRowView recordPending;

    @BeforeEach
    void setUp() {
        Instant now = Instant.now();

        myConsultation = new AdminConsultationListRowViewImpl(
                1L,
                100L,
                "홍길동",
                "MOBILE",
                "진행 중 상담",
                10L,
                ConsultationStatus.IN_PROGRESS,
                now,
                null,
                null,
                true
        );

        reconsultation = new AdminConsultationListRowViewImpl(
                2L,
                101L,
                "김철수",
                "MOBILE",
                "재상담 요약",
                20L,
                ConsultationStatus.DONE,
                now,
                now,
                1L,
                true
        );

        recordPending = new AdminConsultationListRowViewImpl(
                3L,
                102L,
                "이영희",
                "MOBILE",
                null,
                30L,
                ConsultationStatus.DONE,
                now,
                now,
                null,
                false
        );
    }

    @Test
    void search_all_should_return_all_consultations() {
        when(consultationRepository.searchAdminConsultations(null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, recordPending));

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.ALL, 10L, null, null, null);

        assertThat(result).hasSize(3);
    }

    @Test
    void search_my_should_return_only_my_consultations() {
        when(consultationRepository.searchAdminConsultations(null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, recordPending));

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.MY, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(1L);
    }

    @Test
    void search_reconsult_should_return_only_parent_consultation_exists() {
        when(consultationRepository.searchAdminConsultations(null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, recordPending));

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.RECONSULT, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(2L);
    }

    @Test
    void search_record_pending_should_return_done_without_record() {
        when(consultationRepository.searchAdminConsultations(null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, recordPending));

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.RECORD_PENDING, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(3L);
    }

    /**
     * 테스트용 projection 구현체
     */
    private static class AdminConsultationListRowViewImpl implements AdminConsultationListRowView {

        private final Long consultationId;
        private final Long customerId;
        private final String customerName;
        private final String consultationCategory;
        private final String summaryText;
        private final Long agentId;
        private final ConsultationStatus statusCode;
        private final Instant startedAt;
        private final Instant endedAt;
        private final Long parentConsultationId;
        private final Boolean recordExists;

        public AdminConsultationListRowViewImpl(Long consultationId,
                                                Long customerId,
                                                String customerName,
                                                String consultationCategory,
                                                String summaryText,
                                                Long agentId,
                                                ConsultationStatus statusCode,
                                                Instant startedAt,
                                                Instant endedAt,
                                                Long parentConsultationId,
                                                Boolean recordExists) {
            this.consultationId = consultationId;
            this.customerId = customerId;
            this.customerName = customerName;
            this.consultationCategory = consultationCategory;
            this.summaryText = summaryText;
            this.agentId = agentId;
            this.statusCode = statusCode;
            this.startedAt = startedAt;
            this.endedAt = endedAt;
            this.parentConsultationId = parentConsultationId;
            this.recordExists = recordExists;
        }

        @Override
        public Long getConsultationId() {
            return consultationId;
        }

        @Override
        public Long getCustomerId() {
            return customerId;
        }

        @Override
        public String getCustomerName() {
            return customerName;
        }

        @Override
        public String getConsultationCategory() {
            return consultationCategory;
        }

        @Override
        public String getSummaryText() {
            return summaryText;
        }

        @Override
        public Long getAgentId() {
            return agentId;
        }

        @Override
        public ConsultationStatus getStatusCode() {
            return statusCode;
        }

        @Override
        public Instant getStartedAt() {
            return startedAt;
        }

        @Override
        public Instant getEndedAt() {
            return endedAt;
        }

        @Override
        public Long getParentConsultationId() {
            return parentConsultationId;
        }

        @Override
        public Boolean getRecordExists() {
            return recordExists;
        }
    }
}