package team.sangbu3jo.apimodule.consultation.dto;

import java.util.List;

public record KnowledgeBaseFeedbackResponseDto(
        Long consultationId,
        List<Long> updatedKbIds,
        int updatedCount
) {
}