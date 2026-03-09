package team.sangbu3jo.adminmodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationListResponseDto;
import team.sangbu3jo.adminmodule.consultation.enums.ConsultationTabType;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.customer.domain.Customer;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class AdminConsultationQueryServiceTest {

    @Mock
    private ConsultationRepository consultationRepository;

    @Mock
    private ConsultationRecordRepository consultationRecordRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private AdminConsultationQueryService adminConsultationQueryService;

    private Consultation myConsultation;
    private Consultation reconsultation;
    private Consultation doneWithoutRecord;

    @BeforeEach
    void setUp() {
        myConsultation = Consultation.builder()
                .consultationId(1L)
                .customerId(100L)
                .agentId(10L)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.IN_PROGRESS)
                .priorityCode(Priority.MID)
                .startedAt(Instant.now())
                .build();

        reconsultation = Consultation.builder()
                .consultationId(2L)
                .customerId(101L)
                .agentId(20L)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.DONE)
                .priorityCode(Priority.MID)
                .parentConsultationId(1L)
                .endedAt(Instant.now())
                .build();

        doneWithoutRecord = Consultation.builder()
                .consultationId(3L)
                .customerId(102L)
                .agentId(30L)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.DONE)
                .priorityCode(Priority.MID)
                .endedAt(Instant.now())
                .build();
    }

    @Test
    void search_all_should_return_all_consultations() {
        when(consultationRepository.search(null, null, null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, doneWithoutRecord));

        mockCustomer(100L, "홍길동");
        mockCustomer(101L, "김철수");
        mockCustomer(102L, "이영희");

        mockRecord(1L, "진행 중 상담");
        mockRecord(2L, "재상담 요약");
        when(consultationRecordRepository.findByConsultationId(3L)).thenReturn(Optional.empty());

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.ALL, 10L, null, null, null);

        assertThat(result).hasSize(3);
    }

    @Test
    void search_my_should_return_only_my_consultations() {
        when(consultationRepository.search(null, null, null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, doneWithoutRecord));

        mockCustomer(100L, "홍길동");
        mockRecord(1L, "진행 중 상담");

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.MY, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(1L);
    }

    @Test
    void search_reconsult_should_return_only_parent_consultation_exists() {
        when(consultationRepository.search(null, null, null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, doneWithoutRecord));

        mockCustomer(101L, "김철수");
        mockRecord(2L, "재상담 요약");

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.RECONSULT, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(2L);
    }

    @Test
    void search_record_pending_should_return_done_without_record() {
        when(consultationRepository.search(null, null, null, null, null))
                .thenReturn(List.of(myConsultation, reconsultation, doneWithoutRecord));

        // RECORD_PENDING 판별용: DONE + record 없음인 3번만 최종 남아야 함
        // 2번은 DONE이지만 record가 있으므로 제외
        when(consultationRecordRepository.findByConsultationId(2L))
                .thenReturn(Optional.of(
                        ConsultationRecord.builder()
                                .consultationId(2L)
                                .summaryText("재상담 요약")
                                .build()
                ));

        when(consultationRecordRepository.findByConsultationId(3L))
                .thenReturn(Optional.empty());

        // 최종 DTO 변환 시 3번 customer만 필요
        Customer customer = Customer.builder()
                .customerId(102L)
                .name("이영희")
                .phoneHash("hash-102")
                .addressHash("addr-102")
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(customerRepository.findById(102L)).thenReturn(Optional.of(customer));

        List<AdminConsultationListResponseDto> result =
                adminConsultationQueryService.search(ConsultationTabType.RECORD_PENDING, 10L, null, null, null);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getConsultationId()).isEqualTo(3L);
    }

    private void mockCustomer(Long customerId, String name) {
        Customer customer = Customer.builder()
                .customerId(customerId)
                .name(name)
                .phoneHash("hash-" + customerId)
                .addressHash("addr-" + customerId)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
    }

    private void mockRecord(Long consultationId, String summary) {
        ConsultationRecord record = ConsultationRecord.builder()
                .consultationId(consultationId)
                .summaryText(summary)
                .build();

        when(consultationRecordRepository.findByConsultationId(consultationId))
                .thenReturn(Optional.of(record));
    }
}