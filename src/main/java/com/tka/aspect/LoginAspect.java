package com.tka.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.After;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoginAspect {

	private static final Logger logger = LoggerFactory.getLogger(LoginAspect.class);

	@Before("execution(* com.tka.service.CustomerService.verifyLoginCred(..))")
	public void beforeLogin() {

		logger.info(">>> Before Login : Login verification started");
	}

	@After("execution(* com.tka.service.CustomerService.verifyLoginCred(..))")
	public void afterLogin() {

		logger.info(">>> After Login : Login verification finished");
	}

}