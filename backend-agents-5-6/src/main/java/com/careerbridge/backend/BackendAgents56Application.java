package com.careerbridge.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import java.io.IOException;
import java.net.ServerSocket;

@SpringBootApplication(scanBasePackages = {"com.careerbridge"})
@EntityScan("com.careerbridge")
@EnableJpaRepositories("com.careerbridge")
public class BackendAgents56Application {

	public static void main(String[] args) {
		checkPortAvailability(8090);
		SpringApplication.run(BackendAgents56Application.class, args);
	}

	private static void checkPortAvailability(int port) {
		try (ServerSocket serverSocket = new ServerSocket(port)) {
			// Port is available
		} catch (IOException e) {
			System.err.println("\n====================================================================");
			System.err.println(" CRITICAL ERROR: Port " + port + " is already in use by a Zombie Process! ");
			System.err.println(" DevTools or an IDE background process did not release the port.");
			System.err.println(" Action Required: Please run the following command in your terminal:");
			System.err.println(" taskkill /F /IM java.exe");
			System.err.println("====================================================================\n");
			System.exit(1);
		}
	}

}
