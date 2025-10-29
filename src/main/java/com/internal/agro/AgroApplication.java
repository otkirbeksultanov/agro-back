package com.internal.agro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AgroApplication {

	public static void main(String[] args) {
		SpringApplication.run(AgroApplication.class, args);
	}

}
