package team.sangbu3jo.apimodule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication(scanBasePackages = {
        "team.sangbu3jo.apimodule",   // 👈 1. API 모듈 스캔
        "team.sangbu3jo.coremodule"   // 👈 2. Core 모듈 스캔
})
@EnableJpaRepositories(basePackages = {
        "team.sangbu3jo.apimodule",
        "team.sangbu3jo.coremodule"
})
@EntityScan(basePackages = {
        "team.sangbu3jo.apimodule",
        "team.sangbu3jo.coremodule"
})
public class ApiModuleApplication {
  public static void main(String[] args) {
    SpringApplication.run(ApiModuleApplication.class, args);
  }
}
