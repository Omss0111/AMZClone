package com.tka.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

	private static final Logger logger = LoggerFactory.getLogger(PaymentService.class);

	// Handle Customer Payment Selection

	public String doPayment(String paymentMethod, BigDecimal amount) {

		logger.info("Payment processing started");

		// Validate Order Amount

		if (amount == null || amount.signum() <= 0) {

			logger.warn("Payment failed : Invalid order amount");

			throw new IllegalArgumentException("Invalid order amount.");
		}

		// Currently Only COD Is Supported

		if (!"Cash on Delivery".equalsIgnoreCase(paymentMethod)) {

			logger.warn("Payment failed : Unsupported payment method");

			throw new IllegalArgumentException("Only Cash on Delivery is available.");
		}

		logger.info("Cash on Delivery accepted : Amount Rs. {}", amount);

		logger.info("Payment collection is due at delivery");

		return "Cash on Delivery";
	}

}