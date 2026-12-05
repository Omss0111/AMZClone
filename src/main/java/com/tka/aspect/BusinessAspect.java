package com.tka.aspect;

import java.util.Locale;

import org.aspectj.lang.ProceedingJoinPoint;

import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(0)
public class BusinessAspect {

	private static final Logger logger = LoggerFactory.getLogger(BusinessAspect.class);

	// 1. Select All Required Business Operations

	@Pointcut("execution(* com.tka.service.ShoppingService.addToCart(..)) || "
			+ "execution(* com.tka.service.ShoppingService.removeFromCart(..)) || "
			+ "execution(* com.tka.service.ShoppingService.updateQuantity(..)) || "
			+ "execution(* com.tka.service.CustomerService.updateProfile(..)) || "
			+ "execution(* com.tka.service.CustomerService.changePassword(..)) || "
			+ "execution(* com.tka.service.PaymentService.doPayment(..))")
	public void businessOperations() {

	}

	// 2. Monitor Business Method Execution

	@Around("businessOperations()")
	public Object monitorBusinessOperation(ProceedingJoinPoint joinPoint) throws Throwable {

		// Get Service Class Name

		String className = joinPoint.getSignature().getDeclaringType().getSimpleName();

		// Get Method Name

		String methodName = joinPoint.getSignature().getName();

		// Prepare Business Operation Name

		String operation = className + "." + methodName;

		// Log Method Start

		logger.info("START | {}", operation);

		// Record Starting Time

		long startTime = System.nanoTime();

		try {

			// Execute Original Service Method

			Object result = joinPoint.proceed();

			// Calculate Execution Time

			String executionTime = calculateExecutionTime(startTime);

			// Log Successful Method Execution

			logger.info("SUCCESS | {} | Execution Time: {} ms", operation, executionTime);

			// Return Original Method Result

			return result;

		} catch (Throwable e) {

			// Calculate Execution Time Even On Failure

			String executionTime = calculateExecutionTime(startTime);

			// Identify Exception Class

			String exceptionName = e.getClass().getSimpleName();

			// Expected Business Validation Failure

			if (e instanceof IllegalArgumentException) {

				logger.warn("FAILED | {} | Exception: {} | Execution Time: {} ms", operation, exceptionName,
						executionTime);

			} else {

				// Unexpected System Failure

				logger.error("FAILED | {} | Exception: {} | Execution Time: {} ms", operation, exceptionName,
						executionTime);
			}

			// Rethrow Original Exception

			throw e;
		}
	}

	// 3. Calculate Execution Time In Milliseconds

	private String calculateExecutionTime(long startTime) {

		long endTime = System.nanoTime();

		double executionTime = (endTime - startTime) / 1_000_000.0;

		return String.format(Locale.ROOT, "%.3f", executionTime);
	}

}