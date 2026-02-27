package team.sangbu3jo.apimodule;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // api-module에서 application-test.yml 사용중
class ApiModuleApplicationTests {

	@Test
	void contextLoads() {
	}

}
