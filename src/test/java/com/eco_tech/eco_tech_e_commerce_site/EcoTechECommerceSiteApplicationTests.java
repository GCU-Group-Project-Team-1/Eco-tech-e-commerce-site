package com.eco_tech.eco_tech_e_commerce_site;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Flyway is off here so running the tests never changes anyone's database
@SpringBootTest(properties = "spring.flyway.enabled=false")
class EcoTechECommerceSiteApplicationTests {

	@Test
	void contextLoads() {
	}

}
