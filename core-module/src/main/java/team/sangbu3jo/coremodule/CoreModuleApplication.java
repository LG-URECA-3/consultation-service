package team.sangbu3jo.coremodule;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CoreModuleApplication {
	
	/**
	 *  application-local.yml에서 consultation.seed.enabled=true 설정 시 상담 초기 데이터 세팅
	 */
	public static void main(String[] args) {
		SpringApplication.run(CoreModuleApplication.class, args);
	}

}
