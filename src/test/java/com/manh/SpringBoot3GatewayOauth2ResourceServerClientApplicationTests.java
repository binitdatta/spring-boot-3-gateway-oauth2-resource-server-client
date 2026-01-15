package com.manh;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.security.oauth2.provider.enabled=false"
})//@Disabled("Disabled until context configuration is finalized")
class SpringBoot3GatewayOauth2ResourceServerClientApplicationTests {

	@Test
	void contextLoads() {
	}

}
