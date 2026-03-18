package team.sangbu3jo.apimodule.consultation.service;

import java.util.List;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;
import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.knowledgebase.repository.KnowledgeBaseRepository;

@Service
@RequiredArgsConstructor
public class KnowledgeBaseQueryService {

    private final KnowledgeBaseRepository knowledgeBaseRepository;

    public List<ConsultationContextCacheDto.FaqDto> getTopFaqs(ProductLineCode productLineCode) {

        if (productLineCode == null) {
            return List.of();
        }

        return knowledgeBaseRepository
                .findTop5ByProductLineCodeOrderByHitCountDesc(productLineCode)
                .stream()
                .map(kb -> new ConsultationContextCacheDto.FaqDto(
                        kb.getKbId(),
                        kb.getProductLineCode() != null ? kb.getProductLineCode().name() : null,
                        kb.getRequest(),
                        kb.getAnswer(),
                        null
                ))
                .toList();
    }
}