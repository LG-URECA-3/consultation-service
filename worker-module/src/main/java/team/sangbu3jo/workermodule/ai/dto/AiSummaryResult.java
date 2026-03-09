package team.sangbu3jo.workermodule.ai.dto;

import java.util.List;

public record AiSummaryResult(
        String summary,
        List<String> keywords
) {
}