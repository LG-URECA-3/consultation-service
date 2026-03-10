package team.sangbu3jo.workermodule.ai.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.*;
import team.sangbu3jo.coremodule.outbox.dto.ConsultationSummaryCompletedEventPayload;
import team.sangbu3jo.workermodule.ai.dto.AiSummaryResult;
import team.sangbu3jo.workermodule.outbox.service.WorkerOutboxEventService;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationSummaryService {

    private final ConsultationRepository consultationRepository;
    private final ConsultationRecordRepository recordRepository;
    private final ConsultationMessageRepository messageRepository;
    private final KeywordRepository keywordRepository;
    private final RecordKeywordRepository recordKeywordRepository;

    private final GeminiService geminiService;
    private final SensitiveDataMaskingService maskingService;
    private final WorkerOutboxEventService workerOutboxEventService;

    @Transactional
    public void processAndSaveSummary(Long consultationId) {
        Consultation consultation = consultationRepository.findById(consultationId)
                .orElseThrow(() -> new IllegalArgumentException("해당 상담이 존재하지 않습니다. consultationId=" + consultationId));

        if (consultation.getStatusCode() != ConsultationStatus.DONE) {
            throw new IllegalStateException("종료되지 않은 상담은 요약할 수 없습니다. consultationId=" + consultationId);
        }

        if (isAlreadySummarized(consultationId)) {
            log.info("이미 요약 완료된 상담입니다. Gemini 호출을 건너뜁니다. consultationId={}", consultationId);
            return;
        }

        List<ConsultationMessage> messages =
                messageRepository.findByConsultationIdOrderByMessageSeqAsc(consultationId);

        if (messages.isEmpty()) {
            throw new IllegalArgumentException("해당 상담의 대화 내용이 없습니다. consultationId=" + consultationId);
        }

        String rawConversation = buildConversation(messages);
        String maskedConversation = maskingService.mask(rawConversation);

        log.info("AI 요약 시작 consultationId={}", consultationId);
        AiSummaryResult result = geminiService.summarizeText(maskedConversation);

        ConsultationRecord savedRecord =
                saveAiSummaryAndKeywords(consultationId, result.summary(), result.keywords());

        ConsultationSummaryCompletedEventPayload payload =
                new ConsultationSummaryCompletedEventPayload(
                        consultationId,
                        savedRecord.getRecordId(),
                        Instant.now()
                );

        workerOutboxEventService.saveConsultationSummaryCompletedEvent(consultationId, payload);
    }

    private boolean isAlreadySummarized(Long consultationId) {
        return recordRepository.findByConsultationId(consultationId)
                .map(record -> record.getSummaryText() != null && !record.getSummaryText().isBlank())
                .orElse(false);
    }

    private String buildConversation(List<ConsultationMessage> messages) {
        StringBuilder chatBuilder = new StringBuilder();

        for (ConsultationMessage msg : messages) {
            String senderName = switch (msg.getSenderType()) {
                case AGENT -> "상담사";
                case CUSTOMER -> "고객";
                case SYSTEM -> "시스템";
            };

            chatBuilder.append(senderName)
                    .append(": ")
                    .append(msg.getContent())
                    .append("\n");
        }

        return chatBuilder.toString();
    }

    @Transactional
    public ConsultationRecord saveAiSummaryAndKeywords(Long consultationId, String summary, List<String> keywords) {
        ConsultationRecord record = recordRepository.findByConsultationId(consultationId)
                .orElseGet(() -> ConsultationRecord.builder()
                        .consultationId(consultationId)
                        .summaryText(summary)
                        .build());

        record.updateSummaryText(summary);
        ConsultationRecord savedRecord = recordRepository.save(record);

        if (keywords == null || keywords.isEmpty()) {
            log.info("키워드 없음 consultationId={}", consultationId);
            return savedRecord;
        }

        for (String kwName : keywords) {
            if (kwName == null || kwName.isBlank()) {
                continue;
            }

            Keyword keyword = keywordRepository.findByKeywordName(kwName)
                    .orElseGet(() -> keywordRepository.save(
                            Keyword.builder().keywordName(kwName).build()
                    ));

            boolean alreadyExists = recordKeywordRepository
                    .existsByRecordIdAndKeywordId(savedRecord.getRecordId(), keyword.getKeywordId());

            if (!alreadyExists) {
                recordKeywordRepository.save(RecordKeyword.builder()
                        .recordId(savedRecord.getRecordId())
                        .keywordId(keyword.getKeywordId())
                        .sourceCode(SourceCode.LLM)
                        .weight(1.0f)
                        .build());
            }
        }

        log.info("AI 요약 및 키워드 저장 완료 consultationId={}", consultationId);
        return savedRecord;
    }
}