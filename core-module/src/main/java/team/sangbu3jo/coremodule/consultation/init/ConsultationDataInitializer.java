package team.sangbu3jo.coremodule.consultation.init;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import team.sangbu3jo.coremodule.consultation.repository.TeamRepository;

/**
 * templates/ JSON 파일을 읽어 상담 초기 데이터를 DB에 세팅한다.
 * 로딩 순서: teams → users → customers → consultations (이슈 타입은 상담 처리 중 필요 시 생성) → consultation_messages.
 * 
 * 활성화: application.yml 등에 spring.consultation.seed.enabled=true 설정.
 */
@Component
@ConditionalOnProperty(name = "consultation.seed.enabled", havingValue = "true")
public class ConsultationDataInitializer {

    private static final Logger log = LoggerFactory.getLogger(ConsultationDataInitializer.class);

    private final TeamRepository teamRepository;
    private final ConsultationSeedService consultationSeedService;

    public ConsultationDataInitializer(TeamRepository teamRepository,
                                       ConsultationSeedService consultationSeedService) {
        this.teamRepository = teamRepository;
        this.consultationSeedService = consultationSeedService;
    }

    @PostConstruct
    public void run() {
        if (alreadySeeded()) {
            log.info("Consultation seed skipped: data already present.");
            return;
        }
        log.info("Consultation seed started.");
        try {
            consultationSeedService.runSeed();
            log.info("Consultation seed completed.");
        } catch (Exception e) {
            log.error("Consultation seed failed.", e);
            throw new RuntimeException("Consultation seed failed.", e);
        }
    }

    private boolean alreadySeeded() {
        return teamRepository.count() > 0;
    }
}
