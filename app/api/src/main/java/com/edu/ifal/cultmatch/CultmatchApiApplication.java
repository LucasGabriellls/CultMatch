package com.edu.ifal.cultmatch;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class CultmatchApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(CultmatchApiApplication.class, args);
	}

}
