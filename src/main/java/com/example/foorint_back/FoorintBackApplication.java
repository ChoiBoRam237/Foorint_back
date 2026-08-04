package com.example.foorint_back;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
@ComponentScan("com.example.foorint_back")
public class FoorintBackApplication {

	public static void main(String[] args) {
		SpringApplication.run(FoorintBackApplication.class, args);
	}

}
