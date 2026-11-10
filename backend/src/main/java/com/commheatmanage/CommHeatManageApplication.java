package com.commheatmanage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class CommHeatManageApplication {
	public static void main(String[] args) {
		SpringApplication.run(CommHeatManageApplication.class, args);
	}
}
