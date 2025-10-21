package com.example.data_quality;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class DataQualityApplication {

	public static void main(String[] args) {
		SpringApplication.run(DataQualityApplication.class, args);
	}

}
