package com.gorent.gorent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

/*(exclude = DataSourceAutoConfiguration.class)*/
@org.springframework.scheduling.annotation.EnableScheduling
@SpringBootApplication
public class GorentApplication {

	
	public static void main(String[] args) {
		SpringApplication.run(GorentApplication.class, args);
	}

}
