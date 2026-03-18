package team.sangbu3jo.apimodule.consultation.dto;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;

public record KnowledgeBaseFeedbackRequestDto(
        @NotEmpty
        List<Long> kbIds
) {
}