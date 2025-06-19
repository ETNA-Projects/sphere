package com.quest.etna;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test") // on force Spring à chercher application-test.properties
class QuestWebJavaApplicationTests {

	@Test
	void contextLoads() {
	}

}
