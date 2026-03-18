package team.sangbu3jo.apimodule.consultation.dto;

public record AnswerEvaluationResponseDto(
        Long consultationId,
        Boolean resolved,
        Long selectedKbId
) {
}