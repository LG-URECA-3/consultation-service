package team.sangbu3jo.apimodule.consultation.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import team.sangbu3jo.apimodule.auth.jwt.JwtProvider;
import team.sangbu3jo.apimodule.consultation.service.ConsultationQueueService;
import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ConsultationControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired JwtProvider jwtProvider;

    @Autowired ConsultationRepository consultationRepository;
    @Autowired ConsultationRecordRepository consultationRecordRepository;
    @Autowired ConsultationMessageRepository consultationMessageRepository;

    @Autowired ConsultationQueueService consultationQueueService;
    @Autowired StringRedisTemplate stringRedisTemplate;

    private Long consultationId;
    private Long waitingConsultationId;
    private String accessToken;

    @BeforeEach
    void setUp() {
        // DB / Redis 정리
        consultationMessageRepository.deleteAll();
        consultationRecordRepository.deleteAll();
        consultationRepository.deleteAll();
        stringRedisTemplate.delete("waiting:consultations");
        stringRedisTemplate.delete("consultation:context:1");
        stringRedisTemplate.delete("consultation:context:2");
        stringRedisTemplate.delete("consultation:context:3");

        // 1) 상세/목록 조회용 DONE 상담 저장
        Consultation doneConsultation = Consultation.builder()
                .customerId(100L)
                .agentId(200L)
                .channelCode(ChannelType.CHAT)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.DONE)
                .issueTypeId(1L)
                .finalResultCode(null)
                .priorityCode(Priority.MID)
                .parentConsultationId(null)
                .startedAt(Instant.now())
                .endedAt(Instant.now())
                .viewCount(0)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Consultation savedDone = consultationRepository.save(doneConsultation);
        this.consultationId = savedDone.getConsultationId();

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

        // 2) assign / waiting 테스트용 WAITING 상담 저장
        Consultation waitingConsultation = Consultation.builder()
                .customerId(101L)
                .agentId(null)
                .channelCode(ChannelType.CALL)
                .productLineCode(ProductLineCode.MOBILE)
                .statusCode(ConsultationStatus.WAITING)
                .issueTypeId(2L)
                .finalResultCode(null)
                .priorityCode(Priority.MID)
                .parentConsultationId(null)
                .startedAt(null)
                .endedAt(null)
                .viewCount(0)
                .createdAt(Instant.now())
                .updatedAt(Instant.now())
                .build();

        Consultation savedWaiting = consultationRepository.save(waitingConsultation);
        this.waitingConsultationId = savedWaiting.getConsultationId();

        // waiting queue 등록
        consultationQueueService.enqueueWaitingConsultation(waitingConsultationId);

        // JWT
        this.accessToken = jwtProvider.generateAccessToken(
                200L,
                "agent@test.com",
                "AGENT"
        );
    }

    @Test
    void list_should_return_200_with_bearer_token() throws Exception {
        mockMvc.perform(
                        get("/api/v1/consultations")
                                .header("Authorization", "Bearer " + accessToken)
                )
                .andExpect(status().isOk());
    }

    @Test
    void detail_should_return_200_with_bearer_token() throws Exception {
        mockMvc.perform(
                        get("/api/v1/consultations/" + consultationId)
                                .header("Authorization", "Bearer " + accessToken)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.consultationId", is(consultationId.intValue())))
                .andExpect(jsonPath("$.data.summaryText", is("요금제 변경 문의 요약")));
    }

    @Test
    void list_should_return_401_without_token() throws Exception {
        mockMvc.perform(get("/api/v1/consultations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void create_should_return_200() throws Exception {
        String requestBody = """
                {
                  "customerId": 1,
                  "channel": "CHAT",
                  "productLineCode": "MOBILE",
                  "issueTypeId": 1,
                  "priority": "MID",
                  "initialMessage": "상담 신청합니다."
                }
                """;

        mockMvc.perform(
                        post("/api/v1/consultations")
                                .header("Authorization", "Bearer " + accessToken) // ✨ 여기 추가
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.consultationId", notNullValue()))
                .andExpect(jsonPath("$.data.status", is("WAITING")));
    }

    @Test
    void assign_should_return_200() throws Exception {
        mockMvc.perform(
                        post("/api/v1/consultations/" + waitingConsultationId + "/assign")
                                .header("Authorization", "Bearer " + accessToken) // ✨ 여기 추가
                                .header("X-USER-ID", 1L)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.consultationId", is(waitingConsultationId.intValue())))
                .andExpect(jsonPath("$.data.agentId", is(1)))
                .andExpect(jsonPath("$.data.status", is("IN_PROGRESS")));
    }

    @Test
    void waiting_list_should_return_200() throws Exception {
        mockMvc.perform(
                        get("/api/v1/consultations/waiting")
                                .header("Authorization", "Bearer " + accessToken) // ✨ 여기 추가
                                .param("limit", "10")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].consultationId", is(waitingConsultationId.intValue())))
                .andExpect(jsonPath("$.data[0].statusCode", is("WAITING")));
    }

    @Test
    void waiting_count_should_return_200() throws Exception {
        mockMvc.perform(
                        get("/api/v1/consultations/waiting/count")
                                .header("Authorization", "Bearer " + accessToken) // ✨ 여기 추가
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.waitingCount", is(1)));
    }
}