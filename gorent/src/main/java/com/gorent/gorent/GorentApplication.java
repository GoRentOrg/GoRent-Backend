package com.gorent.gorent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;


@SpringBootApplication(exclude = DataSourceAutoConfiguration.class)
public class GorentApplication {

	
	public static void main(String[] args) {
		SpringApplication.run(GorentApplication.class, args);
	}

}
