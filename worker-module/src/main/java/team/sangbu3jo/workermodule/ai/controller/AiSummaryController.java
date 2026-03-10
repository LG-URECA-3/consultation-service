package team.sangbu3jo.workermodule.ai.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import team.sangbu3jo.workermodule.ai.service.ConsultationSummaryService;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiSummaryController {

    private final ConsultationSummaryService summaryService;

    @PostMapping("/summary/{consultationId}")
    public ResponseEntity<String> generateSummary(@PathVariable Long consultationId) {
        try {
            // 서비스 로직 호출
            summaryService.processAndSaveSummary(consultationId);
            return ResponseEntity.ok(consultationId + "번 상담 요약 및 키워드 저장이 완료되었습니다.");

        } catch (IllegalArgumentException e) {
            // 대화 내역이 없는 경우 등
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            // 파싱 에러, AI 통신 에러 등
            return ResponseEntity.internalServerError().body("요약 처리 중 오류가 발생했습니다: " + e.getMessage());
        }
    }
}