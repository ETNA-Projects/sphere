package com.quest.etna;

import com.quest.etna.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.quest.etna")
@EnableJpaRepositories("com.quest.etna.repositories")
@EntityScan("com.quest.etna.model")
public class QuestWebJavaApplication {

	public static void main(String[] args) {
		SpringApplication.run(QuestWebJavaApplication.class, args);
	}

	@Bean
	CommandLineRunner init(UserRepository userRepository) {
		return args -> {
			System.out.println("Users in DB: " + userRepository.count());
		};
	}
}
