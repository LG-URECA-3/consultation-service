package team.sangbu3jo.workermodule.ai.application;

import com.google.genai.Client;
import com.google.genai.types.GenerateContentResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class GeminiService {

    @Value("${gemini.api.key}")
    private String apiKey;

    public String summarizeText(String rawText) {
        // 1. AI에게 내릴 명령(Prompt) 작성
        String prompt = "당신은 통신사 상담 내역을 분석하여 FAQ 데이터베이스와의 유사도를 측정하기 위한 '표준 요약문' 생성 전문가입니다. 상담 원문이 주어지면, 아래 가이드라인에 따라 검색 효율이 가장 높은 형태의 요약문을 생성하세요. \n" +
                "\n" +
                "[요약 가이드라인] \n" +
                "1. 용어 표준화: 고객의 비정형 표현을 통신 전문 용어로 변환하십시오. \n" +
                "2. 핵심 구조: [서비스/대상] [현상/문제] [사용자 의도]의 구조로 단문을 작성하십시오. \n" +
                "3. 노이즈 제거: 상담원의 인사말, 공감 멘트, 사적인 대화는 모두 제외하고 '고객의 목적'에만 집중하십시오. \n" +
                "4. 문체: '~함', '~함에 따른 ~요청'과 같은 명사형 구문으로 마칩니다. \n" +
                "5. FAQ 최적화: 유사한 상황의 다른 상담과 비교했을 때 '동일한 질문'으로 분류될 수 있도록 일반화하여 작성하십시오. \n" +
                "\n" +
                "[출력 형식] - Summary: {표준 요약문} - Keywords: {쉼표로 구분된 핵심 키워드 3~5개}\n" + rawText;

        try {
            log.info("Gemini API (SDK) 호출 중...");

            // 2. GenAI SDK Client 생성 (yaml에 있는 api key 사용)
            // 참고: new Client()만 쓰면 시스템 환경변수(GEMINI_API_KEY)를 찾으려 할 수 있으므로
            // 안전하게 builder를 통해 application-local.yml의 키를 직접 주입합니다.
            // (SDK 버전에 따라 new Client()를 그대로 쓰셔도 됩니다)
            Client client = Client.builder().apiKey(apiKey).build();

            // 3. API 호출
            GenerateContentResponse response = client.models.generateContent(
                    "gemini-3-flash-preview",
                    prompt,
                    null
            );

            // 4. 결과 반환
            String summary = response.text();
            log.info("요약 완료: {}", summary);
            return summary;

        } catch (Exception e) {
            log.error("Gemini API 호출 중 오류 발생: {}", e.getMessage(), e);
            return "요약을 생성하는 중 오류가 발생했습니다.";
        }
    }
}