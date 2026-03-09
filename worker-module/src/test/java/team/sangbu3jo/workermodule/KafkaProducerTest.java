package team.sangbu3jo.workermodule;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import team.sangbu3jo.workermodule.kafka.KafkaProducerService;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

@SpringBootTest
public class KafkaProducerTest {

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Test
    @DisplayName("kafka 메시지 pub 테스트")
    void kafkaPubTest() throws InterruptedException {
//        Long consultationId = 2L;
        List<Long> ids = LongStream.rangeClosed(2, 9)
                .boxed()
                .collect(Collectors.toList());

        System.out.println(">>> kafka 전송 시작!");
//        kafkaProducerService.sendMessage(consultationId);
        ids.forEach(id -> {
            kafkaProducerService.sendMessage(id);
            System.out.println("Sent ID: " + id);
        });

        Thread.sleep(2000);
    }
}
