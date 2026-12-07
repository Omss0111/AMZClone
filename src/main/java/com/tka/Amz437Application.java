package com.tka;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class Amz437Application {

	private static final Logger logger = LoggerFactory.getLogger(Amz437Application.class);

	public static void main(String[] args) {

		SpringApplication.run(Amz437Application.class, args);

		logger.info("Application Started Successfully.");
	}

}