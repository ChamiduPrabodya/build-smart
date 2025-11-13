package com.buildsmart;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

@SpringBootApplication
public class BuildsmartFinanceApplication {

	public static void main(String[] args) {
		ConfigurableApplicationContext context = SpringApplication.run(BuildsmartFinanceApplication.class, args);
		displayApplicationUrl(context);
	}

	private static void displayApplicationUrl(ConfigurableApplicationContext context) {
		Environment env = context.getEnvironment();
		String port = env.getProperty("server.port", "8080");
		
		System.out.println("\n" + "=".repeat(60));
		System.out.println("✅ BuildSmart Application started successfully!");
		System.out.println("=".repeat(60));
		System.out.println("🌐 Available Modules:");
		System.out.println("   🔐 Login:       http://localhost:" + port + "/login.html");

	}

}
