package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;

@ExtendWith(MockitoExtension.class)
class CustomerQueryServiceTest {

    @Mock
    CustomerRepository customerRepository;

    @InjectMocks
    CustomerQueryService customerQueryService;

    @Test
    void getCustomerSummary_when_customer_not_found_should_return_default_customerDto() {
        // given
        Long newCustomerId = 9999L;
        when(customerRepository.findById(newCustomerId)).thenReturn(Optional.empty());

        // when
        ConsultationContextCacheDto.CustomerDto dto = customerQueryService.getCustomerSummary(newCustomerId);

        // then (기본값 정책에 맞게 검증)
        assertThat(dto.customerId()).isEqualTo(newCustomerId);
        assertThat(dto.name()).isEqualTo("신규 고객");
        assertThat(dto.totalConsultCount()).isEqualTo(0);
        assertThat(dto.lastConsultedAt()).isNull();
    }
}