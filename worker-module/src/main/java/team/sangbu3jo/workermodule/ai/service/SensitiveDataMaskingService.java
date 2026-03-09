package team.sangbu3jo.workermodule.ai.service;

import org.springframework.stereotype.Service;

@Service
public class SensitiveDataMaskingService {

    public String mask(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            return rawText;
        }

        String masked = rawText;

        // 휴대폰 번호: 010-1234-5678 -> 010-****-5678
        masked = masked.replaceAll("(01[016789])-(\\d{3,4})-(\\d{4})", "$1-****-$3");

        // 카드번호: 1234-5678-9012-3456 -> ****-****-****-3456
        masked = masked.replaceAll("(\\d{4})-(\\d{4})-(\\d{4})-(\\d{4})", "****-****-****-$4");

        return masked;
    }
}