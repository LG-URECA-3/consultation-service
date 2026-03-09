package team.sangbu3jo.workermodule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.kafka.annotation.EnableKafka;

@EnableKafka
@SpringBootApplication(scanBasePackages = "team.sangbu3jo")
@EntityScan(basePackages = "team.sangbu3jo.coremodule")
@EnableJpaRepositories(basePackages = "team.sangbu3jo.coremodule")
public class WorkerModuleApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkerModuleApplication.class, args);
    }
}