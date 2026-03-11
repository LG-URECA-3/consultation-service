package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.support.error.ApiException;
import team.sangbu3jo.apimodule.support.error.ErrorCode;
import team.sangbu3jo.coremodule.customer.domain.Customer;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;
import team.sangbu3jo.coremodule.security.crypto.HashUtil;

import static org.apache.kafka.common.requests.DeleteAclsResponse.log;

@Service
@RequiredArgsConstructor
public class CustomerLookupService {

    private final CustomerRepository customerRepository;

    @Value("${app.crypto.hash-secret:}")
    private String hashSecret;

    @Transactional(readOnly = true)
    public Long resolveCustomerId(String customerName, String phone) {
        String normalizedName = normalizeName(customerName);
        String formattedPhone = formatPhoneForSeed(phone);

        if (normalizedName == null || formattedPhone == null) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of("message", "customerName, phone은 필수입니다.")
            );
        }

        String phoneHash = hash(formattedPhone);

        log.info("lookup customerName={}", customerName);
        log.info("lookup phone raw={}", phone);
        log.info("lookup phone formatted={}", formattedPhone);
        log.info("lookup phoneHash={}", phoneHash);

        List<Customer> customers =
                customerRepository.findAllByNameAndPhoneHash(normalizedName, phoneHash);

        if (customers.isEmpty()) {
            throw new ApiException(
                    ErrorCode.CUSTOMER_NOT_FOUND,
                    Map.of(
                            "customerName", normalizedName,
                            "phone", formattedPhone
                    )
            );
        }

        if (customers.size() > 1) {
            throw new ApiException(
                    ErrorCode.INVALID_REQUEST,
                    Map.of(
                            "message", "동일한 이름/연락처 고객이 여러 명 존재합니다.",
                            "matchCount", customers.size()
                    )
            );
        }

        return customers.get(0).getCustomerId();
    }

    private String hash(String value) {
        if (hashSecret != null && !hashSecret.isBlank()) {
            return HashUtil.hmacSha256(value, hashSecret);
        }
        return HashUtil.sha256(value);
    }

    private String normalizeName(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String formatPhoneForSeed(String phone) {
        if (phone == null) return null;

        String digits = phone.replaceAll("\\D", "");
        if (digits.length() == 11) {
            return digits.substring(0, 3) + "-" +
                    digits.substring(3, 7) + "-" +
                    digits.substring(7);
        }
        if (digits.length() == 10) {
            return digits.substring(0, 3) + "-" +
                    digits.substring(3, 6) + "-" +
                    digits.substring(6);
        }

        String trimmed = phone.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}