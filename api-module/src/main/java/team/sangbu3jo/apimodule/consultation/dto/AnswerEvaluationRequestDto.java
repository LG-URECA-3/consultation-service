package team.sangbu3jo.apimodule.consultation.dto;

import jakarta.validation.constraints.NotNull;

public record AnswerEvaluationRequestDto(

        @NotNull
        Long consultationId,

        @NotNull
        Boolean resolved,

        Long selectedKbId,

        Boolean aiHelpful
) {
}