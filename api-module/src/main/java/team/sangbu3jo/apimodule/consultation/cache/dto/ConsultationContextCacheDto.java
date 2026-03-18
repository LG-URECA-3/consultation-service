package team.sangbu3jo.apimodule.consultation.cache.dto;

import java.time.Instant;
import java.util.List;

public record ConsultationContextCacheDto(
        Long consultationId,
        CustomerDto customer,
        List<RecentConsultationDto> recentConsultations,
        CurrentConsultationDto currentConsultation,
        List<FaqDto> faqList,
        String initialMessage,
        Instant warmedAt,
        String faqAiAnswer,
        Boolean faqAiAnswerLiked
) {
    public record CustomerDto(
            Long customerId,
            String name,
            String grade,
            String gender,
            Integer age,
            Integer totalConsultCount,
            Instant lastConsultedAt,
            String phoneMask,
            String emailMask
    ) {}

    public record RecentConsultationDto(
            Long consultationId,
            String statusCode,
            String channelCode,
            String productLineCode,
            String summaryText,
            Instant endedAt,
            String priceSensitivity,
            String decisionStyle,
            String anxietyLevel,
            String sentimentLabel
    ) {}

    public record CurrentConsultationDto(
            Long consultationId,
            Long customerId,
            Long agentId,
            String statusCode,
            String channelCode,
            String productLineCode,
            Long issueTypeId,
            String priorityCode
    ) {}

    public record FaqDto(
            Long kbId,
            String productLineCode,
            String request,
            String answer,
            Boolean customerLiked
    ) {}
}