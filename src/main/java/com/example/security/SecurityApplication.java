package com.example.security;

import com.example.security.model.CustomUser;
import com.example.security.model.Role;
import com.example.security.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SecurityApplication {

	public static void main(String[] args) {
		SpringApplication.run(SecurityApplication.class, args);
	}

	@Bean
	CommandLineRunner seedDefaultAdmin(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder
	) {
		return args -> {
			String adminUsername = "admin";
			try {
				CustomUser existingAdmin = userRepository.findUserByUsername(adminUsername);
				if (existingAdmin != null) {
					return;
				}
			} catch (Exception ignored) {
				// User does not exist yet
			}

			CustomUser admin = new CustomUser();
			admin.setUsername(adminUsername);
			admin.setFirstName("Store");
			admin.setLastName("Admin");
			admin.setEmail("admin@maisone.local");
			admin.setPassword(passwordEncoder.encode("Admin1234!"));
			admin.setRole(Role.ADMIN);

			try {
				userRepository.register(admin);
				System.out.println("Default ADMIN seeded: admin");
			} catch (Exception e) {
				System.out.println("Admin seed failed: " + e.getMessage());
			}
		};
	}
}
