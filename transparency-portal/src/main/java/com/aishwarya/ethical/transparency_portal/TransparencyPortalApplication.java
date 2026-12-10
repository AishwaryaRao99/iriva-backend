package com.aishwarya.ethical.transparency_portal;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class TransparencyPortalApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransparencyPortalApplication.class, args);
	}

}
