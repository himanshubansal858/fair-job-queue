package com.himanshu.fairjobqueue;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class FairJobQueueApplication {

	public static void main(String[] args) {
		SpringApplication.run(FairJobQueueApplication.class, args);
	}

}
