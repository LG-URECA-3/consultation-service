package team.sangbu3jo.coremodule.consultation.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * DB customers.grade 한글 값과 CustomerGrade enum 상수 매핑.
 */
@Converter(autoApply = false)
public class CustomerGradeConverter implements AttributeConverter<CustomerGrade, String> {

    private static final Map<CustomerGrade, String> TO_DB = Stream.of(
        Map.entry(CustomerGrade.NORMAL, "일반"),
        Map.entry(CustomerGrade.SILVER, "실버"),
        Map.entry(CustomerGrade.GOLD, "골드"),
        Map.entry(CustomerGrade.DIAMOND, "다이아몬드"),
        Map.entry(CustomerGrade.VIP, "VIP"),
        Map.entry(CustomerGrade.VVIP, "VVIP")
    ).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

    private static final Map<String, CustomerGrade> FROM_DB = TO_DB.entrySet().stream()
        .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));

    @Override
    public String convertToDatabaseColumn(CustomerGrade attribute) {
        return attribute == null ? null : TO_DB.get(attribute);
    }

    @Override
    public CustomerGrade convertToEntityAttribute(String dbData) {
        return dbData == null ? null : FROM_DB.get(dbData);
    }

    /** JSON/한글 입력값으로 enum 조회 (시드 등에서 사용) */
    public static CustomerGrade fromKorean(String korean) {
        if (korean == null) return CustomerGrade.NORMAL;
        return FROM_DB.getOrDefault(korean, CustomerGrade.NORMAL);
    }
}
