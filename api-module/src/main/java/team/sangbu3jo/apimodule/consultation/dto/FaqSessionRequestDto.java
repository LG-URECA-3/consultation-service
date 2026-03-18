package team.sangbu3jo.apimodule.consultation.dto;

import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class FaqSessionRequestDto {

    private String sessionId;
    private String aiAnswer;
    private Boolean aiAnswerLiked;
    private List<FaqItem> faqs;

    @Getter
    @NoArgsConstructor
    public static class FaqItem {
        private String question;
        private String answer;
        private Boolean liked;
    }
}
