package com.bhargavspring.demoApp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
		"spring.datasource.url=jdbc:h2:mem:context-test",
		"spring.datasource.username=sa",
		"spring.datasource.password=",
		"dummyjson.temporal.enabled=false"
})
class DemoAppApplicationTests {

	@Test
	void contextLoads() {
	}

}
