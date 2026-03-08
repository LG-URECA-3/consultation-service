package team.sangbu3jo.workermodule.ai.application;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationSummaryService {

    private final ConsultationRecordRepository recordRepository;
    private final KeywordRepository keywordRepository;
    private final RecordKeywordRepository recordKeywordRepository;

    // 추가된 의존성
    private final ConsultationMessageRepository messageRepository;
    private final GeminiService geminiService;

    /**
     * 상담 ID를 받아 대화를 조회하고, AI 요약 후 DB에 저장하는 전체 흐름
     */
    @Transactional
    public void processAndSaveSummary(Long consultationId) {
        // 1. DB에서 해당 상담 ID의 메시지 내역 조회
        List<ConsultationMessage> messages = messageRepository.findByConsultationIdOrderByMessageSeqAsc(consultationId);
        if (messages.isEmpty()) {
            throw new IllegalArgumentException("해당 상담 ID(" + consultationId + ")의 대화 내용이 DB에 없습니다.");
        }

        // 2. 메시지 결합
        StringBuilder chatBuilder = new StringBuilder();
        for (ConsultationMessage msg : messages) {
            String senderName = msg.getSenderType().name().equals("AGENT") ? "상담사" : "고객";
            chatBuilder.append(senderName).append(": ").append(msg.getContent()).append("\n");
        }

        // 3. AI 요약 요청
        log.info("{}번 상담 AI 요약 요청 시작...", consultationId);
        String rawAiResult = geminiService.summarizeText(chatBuilder.toString());

        // 4. 결과 파싱
        String[] lines = rawAiResult.split("\n");
        String summaryText = "";
        List<String> keywordList = null;

        for (String line : lines) {
            if (line.startsWith("- Summary:")) {
                summaryText = line.replace("- Summary:", "").trim();
            } else if (line.startsWith("- Keywords:")) {
                String keywordsRaw = line.replace("- Keywords:", "").trim();
                keywordList = Arrays.stream(keywordsRaw.split(","))
                        .map(String::trim)
                        .collect(Collectors.toList());
            }
        }

        if (summaryText.isEmpty() || keywordList == null) {
            throw new RuntimeException("AI 결과 파싱에 실패했습니다. (응답 형태 확인 필요)");
        }

        // 5. DB 저장
        saveAiSummaryAndKeywords(consultationId, summaryText, keywordList);
    }

    /**
     * 기존 DB 저장 로직 (그대로 유지)
     */
    @Transactional
    public void saveAiSummaryAndKeywords(Long consultationId, String summary, List<String> keywords) {
        ConsultationRecord record = recordRepository.findByConsultationId(consultationId)
                .orElse(ConsultationRecord.builder()
                        .consultationId(consultationId)
                        .build());
        record.updateSummaryText(summary);

        ConsultationRecord savedRecord = recordRepository.save(record);

        if (keywords != null) {
            for (String kwName : keywords) {
                Keyword keyword = keywordRepository.findByKeywordName(kwName)
                        .orElseGet(() -> keywordRepository.save(Keyword.builder().keywordName(kwName).build()));

                recordKeywordRepository.save(RecordKeyword.builder()
                        .recordId(savedRecord.getRecordId())
                        .keywordId(keyword.getKeywordId())
                        .sourceCode(SourceCode.LLM)
                        .weight(1.0f)
                        .build());
            }
        }
        log.info("AI summary and {} keywords saved for consultation {}", keywords.size(), consultationId);
    }
}