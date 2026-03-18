package team.sangbu3jo.apimodule.consultation.dto;

import java.util.List;

public record KnowledgeBaseFeedbackRequestDto(
        List<FaqFeedbackItem> faqs
) {
    public record FaqFeedbackItem(
            String question,
            String answer,
            Boolean liked
    ) {}
}