package team.sangbu3jo.apimodule.consultation.service;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;

@Service
@RequiredArgsConstructor
public class CustomerQueryService {

    private final CustomerRepository customerRepository;

    public ConsultationContextCacheDto.CustomerDto getCustomerSummary(Long customerId) {

        return customerRepository.findById(customerId)
                .map(customer -> new ConsultationContextCacheDto.CustomerDto(
                        customer.getCustomerId(),
                        customer.getName(),
                        customer.getGrade() != null ? customer.getGrade().name() : null,
                        customer.getGender() != null ? customer.getGender().name() : null,
                        customer.getAge(),
                        customer.getTotalConsultCount(),
                        customer.getLastConsultedAt(),
                        customer.getPhoneMask(),
                        customer.getEmailMask()
                ))
                .orElseGet(() ->
                        new ConsultationContextCacheDto.CustomerDto(
                                customerId,
                                "신규 고객",
                                null,
                                null,
                                null,
                                0,
                                null,
                                null,
                                null
                        )
                );
    }
}