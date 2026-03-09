package team.sangbu3jo.workermodule.kafka.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public void sendMessage(Long consultationId){
        String TOPIC = "processing-consultation";
        String message = String.valueOf(consultationId);

        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(TOPIC, message);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                // 성공 시: 브로커로부터 받은 메타데이터(오프셋, 파티션) 로그 출력
                log.info(">>> 메시지 전송 성공! [Topic: {}, Partition: {}, Offset: {}]",
                        result.getRecordMetadata().topic(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            } else {
                // 실패 시: 에러 로그 출력 (브로커 다운, 타임아웃 등)
                log.error(">>> 메시지 전송 실패: {}", ex.getMessage());
            }
        });
    }
}
