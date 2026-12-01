package com.example.api;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "POSTGRES_PASSWORD=senha-apenas-para-testes",
		"eureka.client.enabled=false", "app.auth.jwt-secret=chave-apenas-para-testes-com-32-bytes",
		"spring.datasource.url=jdbc:h2:mem:context_test;DB_CLOSE_DELAY=-1"
})
class ApiApplicationTests {

	@Test
	void contextLoads() {
	}

}
