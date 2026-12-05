package com.tka.aspect;

import java.math.BigDecimal;

import org.slf4j.LoggerFactory;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;

import com.tka.service.PaymentService;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

public class PaymentAspectCheck {

	public static void main(String[] args) {

		// 1. Create PaymentService Object

		PaymentService paymentService = new PaymentService();

		// 2. Create Spring AOP Proxy

		AspectJProxyFactory factory = new AspectJProxyFactory(paymentService);

		factory.setProxyTargetClass(true);

		factory.addAspect(BusinessAspect.class);

		PaymentService proxy = factory.getProxy();

		// 3. Capture BusinessAspect Logger Messages

		Logger logger = (Logger) LoggerFactory.getLogger(BusinessAspect.class);

		Level previousLevel = logger.getLevel();

		ListAppender<ILoggingEvent> appender = new ListAppender<>();

		appender.start();

		logger.addAppender(appender);

		logger.setLevel(Level.INFO);

		try {

			// 4. Test Valid COD Payment

			System.out.println("\n===== TEST 1 : VALID COD PAYMENT =====");

			String result = proxy.doPayment("Cash on Delivery", new BigDecimal("499.00"));

			if (!"Cash on Delivery".equals(result)) {

				throw new AssertionError("Valid COD payment test failed.");
			}

			System.out.println("TEST 1 PASSED");

			// 5. Test Invalid Payment Amount

			System.out.println("\n===== TEST 2 : NEGATIVE PAYMENT AMOUNT =====");

			expectFailure(() -> proxy.doPayment("Cash on Delivery", new BigDecimal("-500.00")));

			System.out.println("TEST 2 PASSED");

			// 6. Test Unsupported Payment Method

			System.out.println("\n===== TEST 3 : UNSUPPORTED PAYMENT METHOD =====");

			expectFailure(() -> proxy.doPayment("UPI", new BigDecimal("499.00")));

			System.out.println("TEST 3 PASSED");

			// 7. Verify Aspect Logs

			long startCount = appender.list.stream()
					.filter(event -> event.getFormattedMessage().startsWith("START | PaymentService.doPayment"))
					.count();

			long successCount = appender.list.stream()
					.filter(event -> event.getFormattedMessage().startsWith("SUCCESS | PaymentService.doPayment"))
					.count();

			long failedCount = appender.list.stream()
					.filter(event -> event.getFormattedMessage().startsWith("FAILED | PaymentService.doPayment"))
					.count();

			if (startCount != 3 || successCount != 1 || failedCount != 2) {

				throw new AssertionError("BusinessAspect logging verification failed.");
			}

			// 8. Final Test Result

			System.out.println("\n===== AOP TEST SUMMARY =====");

			System.out.println("START logs   : " + startCount);

			System.out.println("SUCCESS logs : " + successCount);

			System.out.println("FAILED logs  : " + failedCount);

			System.out.println("ALL PAYMENT AOP TESTS PASSED");

		} finally {

			// Restore Logger Configuration

			logger.detachAppender(appender);

			appender.stop();

			logger.setLevel(previousLevel);
		}
	}

	// Verify That Original Exception Is Rethrown

	private static void expectFailure(Runnable operation) {

		try {

			operation.run();

		} catch (IllegalArgumentException e) {

			System.out.println("Expected exception : " + e.getMessage());

			return;
		}

		throw new AssertionError("Expected exception was not thrown.");
	}

}