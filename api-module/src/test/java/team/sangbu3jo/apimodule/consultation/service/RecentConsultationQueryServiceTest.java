package team.sangbu3jo.apimodule.consultation.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import team.sangbu3jo.apimodule.consultation.cache.dto.ConsultationContextCacheDto;

@SpringBootTest
class RecentConsultationQueryServiceTest {

    @Autowired
    private RecentConsultationQueryService recentConsultationQueryService;

    @Test
    void getRecentConsultations_should_return_recent_consultations() {
        // given
        Long customerId = 1L;

        // when
        List<ConsultationContextCacheDto.RecentConsultationDto> result =
                recentConsultationQueryService.getRecentConsultations(customerId);

        // then
        assertThat(result).isNotNull();
        assertThat(result).isNotEmpty();

        result.forEach(dto -> {
            System.out.println("consultationId = " + dto.consultationId());
            System.out.println("statusCode = " + dto.statusCode());
            System.out.println("channelCode = " + dto.channelCode());
            System.out.println("productLineCode = " + dto.productLineCode());
            System.out.println("summaryText = " + dto.summaryText());
            System.out.println("endedAt = " + dto.endedAt());
            System.out.println("----------------------------------");
        });

        // 네가 준 데이터 기준이면 대체로 CALL / MOBILE / DONE 이어야 함
        assertThat(result.get(0).statusCode()).isEqualTo("DONE");
        assertThat(result.get(0).channelCode()).isEqualTo("CALL");
        assertThat(result.get(0).productLineCode()).isEqualTo("MOBILE");
    }
}