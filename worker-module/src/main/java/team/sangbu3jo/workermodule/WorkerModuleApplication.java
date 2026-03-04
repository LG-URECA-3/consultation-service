package team.sangbu3jo.workermodule;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import team.sangbu3jo.workermodule.ai.application.GeminiService;

@SpringBootApplication
public class WorkerModuleApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkerModuleApplication.class, args);
    }

    // 서버가 켜지면 자동으로 아래 코드가 실행됩니다!
    @Bean
    public CommandLineRunner testGemini(GeminiService geminiService) {
        return args -> {
            String testChat = "상담사: 안녕하십니까, 고객님! 기분 좋은 하루를 선물하는 유플러스 상담사 ○○○입니다.\n" +
                    "박철수: 아이고, 상담사 양반. 나 전주 사는 박철순데, 지금 테레비가 안 나와요. 아까까진 잘 나오더니 갑자기 새까매졌어.\n" +
                    "상담사: 갑자기 TV가 나오지 않아 많이 답답하셨겠네요. 제가 신속하게 확인해 드릴 테니 걱정 마세요. 우선 정확한 조회를 위해 고객님 성함 말씀 부탁드려도 될까요?\n" +
                    "박철수: 박 자, 철 자, 수 자요.\n" +
                    "상담사: 네, 박철수 고객님. 소중한 정보 확인 감사합니다. 확인해보니 현재 댁에 있는 셋톱박스 장비에는 신호가 잘 들어가고 있습니다. 혹시 리모컨에서 '외부입력'이라고 적힌 버튼을 찾으실 수 있을까요?\n" +
                    "박철수: 외부... 어, 여기 맨 위에 조그맣게 있네.\n" +
                    "상담사: 네, 잘 찾으셨습니다! 그 버튼을 한 번씩 천천히 눌러보시면 화면 입구가 바뀌면서 다시 방송이 나올 거예요.\n" +
                    "박철수: (잠시 후) 어! 나온다, 나와. 아유, 이게 왜 돌아갔대? 고마워요.\n" +
                    "상담사: 해결되어서 다행입니다. TV가 잠시 길을 잃었었나 보네요. 이외에 다른 더 궁금하시거나 불편한 점은 없으실까요?\n" +
                    "박철수: 응, 이제 잘 나와요. 수고했어요.\n" +
                    "상담사: 네, 고객님. 항상 정성을 다하겠습니다. 지금까지 상담사 ○○○였습니다. 행복한 하루 보내세요!";


            System.out.println("원본 대화: " + testChat);
            String summary = geminiService.summarizeText(testChat);
            System.out.println("========== AI 요약 결과 ==========");
            System.out.println(summary);
            System.out.println("=================================");
        };
    }
}