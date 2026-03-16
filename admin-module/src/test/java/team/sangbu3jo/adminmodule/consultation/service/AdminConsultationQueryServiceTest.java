package team.sangbu3jo.adminmodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationPageResponseDto;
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
        Pageable pageable = PageRequest.of(0, 20);
        Page<AdminConsultationListRowView> page =
                new PageImpl<>(List.of(myConsultation, reconsultation, recordPending), pageable, 3);

        when(consultationRepository.searchAdminConsultations(
                isNull(), isNull(), isNull(),
                eq(10L),
                anyBoolean(), anyBoolean(), anyBoolean(),
                eq(ConsultationStatus.DONE),
                eq(pageable)
        )).thenReturn(page);

        AdminConsultationPageResponseDto result =
                adminConsultationQueryService.search(ConsultationTabType.ALL, 10L, null, null, null, pageable);

        assertThat(result.getContent()).hasSize(3);
        assertThat(result.getPage()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(20);
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(1);
        assertThat(result.isFirst()).isTrue();
        assertThat(result.isLast()).isTrue();
    }

    @Test
    void search_my_should_return_only_my_consultations() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<AdminConsultationListRowView> page =
                new PageImpl<>(List.of(myConsultation), pageable, 1);

        when(consultationRepository.searchAdminConsultations(
                isNull(), isNull(), isNull(),
                eq(10L),
                anyBoolean(), anyBoolean(), anyBoolean(),
                eq(ConsultationStatus.DONE),
                eq(pageable)
        )).thenReturn(page);

        AdminConsultationPageResponseDto result =
                adminConsultationQueryService.search(ConsultationTabType.MY, 10L, null, null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getConsultationId()).isEqualTo(1L);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    void search_reconsult_should_return_only_parent_consultation_exists() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<AdminConsultationListRowView> page =
                new PageImpl<>(List.of(reconsultation), pageable, 1);

        when(consultationRepository.searchAdminConsultations(
                isNull(), isNull(), isNull(),
                eq(10L),
                anyBoolean(), anyBoolean(), anyBoolean(),
                eq(ConsultationStatus.DONE),
                eq(pageable)
        )).thenReturn(page);

        AdminConsultationPageResponseDto result =
                adminConsultationQueryService.search(ConsultationTabType.RECONSULT, 10L, null, null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getConsultationId()).isEqualTo(2L);
    }

    @Test
    void search_record_pending_should_return_done_without_record() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<AdminConsultationListRowView> page =
                new PageImpl<>(List.of(recordPending), pageable, 1);

        when(consultationRepository.searchAdminConsultations(
                isNull(), isNull(), isNull(),
                eq(10L),
                anyBoolean(), anyBoolean(), anyBoolean(),
                eq(ConsultationStatus.DONE),
                eq(pageable)
        )).thenReturn(page);

        AdminConsultationPageResponseDto result =
                adminConsultationQueryService.search(ConsultationTabType.RECORD_PENDING, 10L, null, null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getConsultationId()).isEqualTo(3L);
    }

    @Test
    void search_should_trim_keyword_before_query() {
        Pageable pageable = PageRequest.of(0, 20);
        Page<AdminConsultationListRowView> page =
                new PageImpl<>(List.of(myConsultation), pageable, 1);

        when(consultationRepository.searchAdminConsultations(
                eq("홍길동"), isNull(), isNull(),
                eq(10L),
                anyBoolean(), anyBoolean(), anyBoolean(),
                eq(ConsultationStatus.DONE),
                eq(pageable)
        )).thenReturn(page);

        AdminConsultationPageResponseDto result =
                adminConsultationQueryService.search(ConsultationTabType.ALL, 10L, "  홍길동  ", null, null, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getCustomerName()).isEqualTo("홍길동");
    }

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