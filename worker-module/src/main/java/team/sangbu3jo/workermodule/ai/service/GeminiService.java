package team.sangbu3jo.workermodule.ai.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import team.sangbu3jo.workermodule.ai.dto.AiSummaryResult;
import team.sangbu3jo.workermodule.ai.exception.AiProcessingException;
import team.sangbu3jo.workermodule.ai.exception.AiQuotaExceededException;

@Slf4j
@Service
@RequiredArgsConstructor
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model:gemini-3-flash-preview}")
    private String model;

    private final ObjectMapper objectMapper;

    public AiSummaryResult summarizeText(String rawText) {
        String prompt = """
                당신은 통신사 상담 내역을 분석하여 FAQ 데이터베이스와의 유사도를 측정하기 위한 표준 요약문 생성 전문가입니다.

                아래 가이드라인을 반드시 따르세요.

                [요약 가이드라인]
                1. 고객의 비정형 표현을 통신 전문 용어로 표준화하십시오.
                2. [서비스/대상] [현상/문제] [사용자 의도] 구조의 단문으로 작성하십시오.
                3. 상담원의 인사, 공감 표현, 불필요한 대화는 제거하고 고객 목적 중심으로 요약하십시오.
                4. 문체는 "~함", "~요청함", "~문의함" 같은 명사형으로 마무리하십시오.
                5. 유사 상담과 묶일 수 있도록 일반화된 표현을 사용하십시오.

                [출력 규칙]
                반드시 아래 JSON만 반환하십시오.
                다른 설명, 코드블럭, 마크다운, 문장 추가 금지.

                {
                  "summary": "표준 요약문",
                  "keywords": ["키워드1", "키워드2", "키워드3"]
                }

                [상담 원문]
                """ + rawText;

        try {
            Client client = Client.builder()
                    .apiKey(apiKey)
                    .build();

            GenerateContentResponse response = client.models.generateContent(
                    model,
                    prompt,
                    null
            );

            String responseText = response.text();
            log.info("Gemini 응답: {}", responseText);

            return objectMapper.readValue(responseText, AiSummaryResult.class);

        } catch (Exception e) {
            log.error("Gemini 요약 처리 실패", e);

            String errorMessage = e.getMessage() != null ? e.getMessage() : "";

            if (errorMessage.contains("429") || errorMessage.contains("Quota exceeded")) {
                throw new AiQuotaExceededException("Gemini quota 초과", e);
            }

            throw new AiProcessingException("Gemini 요약 처리에 실패했습니다.", e);
        }
    }
}