package team.sangbu3jo.apimodule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = {
    "team.sangbu3jo" // core-module까지 포함
})
@EnableJpaRepositories(basePackages = "team.sangbu3jo")
@EntityScan(basePackages = "team.sangbu3jo")
public class ApiModuleApplication {
  public static void main(String[] args) {
    SpringApplication.run(ApiModuleApplication.class, args);
  }
}
