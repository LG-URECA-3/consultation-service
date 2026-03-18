package team.sangbu3jo.apimodule.consultation.cache.dto;

import java.util.List;

public record FaqSessionCacheDto(String aiAnswer, Boolean aiAnswerLiked, List<ConsultationContextCacheDto.FaqDto> faqs) {}
