package team.sangbu3jo.apimodule.consultation.controller;

import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;
import team.sangbu3jo.coremodule.consultation.domain.*;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

import java.time.Instant;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ConsultationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired JwtProvider jwtProvider;

    @Autowired ConsultationRepository consultationRepository;
    @Autowired ConsultationRecordRepository consultationRecordRepository;
    @Autowired ConsultationMessageRepository consultationMessageRepository;

    private Long consultationId;
    private String accessToken;

    @BeforeEach
    void setUp() {
        // 1) Consultation 저장 (NOT NULL 컬럼 채우기)
        Consultation c = Consultation.builder()
                .customerId(100L)
                .agentId(200L)
                .channelCode(ChannelType.CHAT)             
                .productLineCode(ProductLineCode.MOBILE)   
                .statusCode(ConsultationStatus.DONE)       
                .issueTypeId(null)
                .finalResultCode(null)
                .priorityCode(Priority.MID)
                .parentConsultationId(null)
                .startedAt(Instant.now())
                .endedAt(Instant.now())
                .viewCount(0)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Consultation saved = consultationRepository.save(c);
        this.consultationId = saved.getConsultationId();

        // 2) Record 저장 (summary_text NOT NULL)
        ConsultationRecord record = ConsultationRecord.builder()
                .consultationId(this.consultationId)
                .summaryText("요금제 변경 문의 요약")
                .customerRequest("요금제를 바꾸고 싶어요")
                .agentAction("가능한 요금제 안내")
                .finalizedBy(200L)
                .finalizedAt(Instant.now())
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();
        consultationRecordRepository.save(record);

        // 3) Messages 저장 (content NOT NULL)
        consultationMessageRepository.save(
                ConsultationMessage.builder()
                        .consultationId(this.consultationId)
                        .senderType(SenderType.CUSTOMER)
                        .content("요금제 변경 가능할까요?")
                        .messageSeq(1)
                        .sentAt(Instant.now())
                        .build()
        );

        consultationMessageRepository.save(
                ConsultationMessage.builder()
                        .consultationId(this.consultationId)
                        .senderType(SenderType.AGENT)
                        .content("네, 가능합니다. 몇 가지 안내드릴게요.")
                        .messageSeq(2)
                        .sentAt(Instant.now())
                        .build()
        );

        // 4) JWT 생성 (JwtAuthenticationFilter가 role/type/email claim을 기대할 수 있어 그대로 넣음)
        // userId/email/role은 필터에서 사용하는 규칙에 맞춰야 함
        this.accessToken = jwtProvider.generateAccessToken(
                200L,
                "agent@test.com",
                "AGENT" // 프로젝트에서 기대하는 role 값과 맞추기
        );
    }

    @Test
    void list_should_return_200_with_bearer_token() throws Exception {
        mockMvc.perform(
                get("/api/v1/consultations")
                        .header("Authorization", "Bearer " + accessToken)
        ).andExpect(status().isOk());
    }

    @Test
    void detail_should_return_200_with_bearer_token() throws Exception {
        mockMvc.perform(
                get("/api/v1/consultations/" + consultationId)
                        .header("Authorization", "Bearer " + accessToken)
        ).andExpect(status().isOk());
    }

    @Test
    void list_should_return_401_without_token() throws Exception {
        mockMvc.perform(get("/api/v1/consultations"))
                .andExpect(status().isUnauthorized());
    }
}