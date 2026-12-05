package com.tka.service;

import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.tka.exception.CustomerNotFoundException;
import com.tka.exception.InvalidLoginException;
import com.tka.exception.InvalidPasswordException;

import com.tka.model.Customer;
import com.tka.repo.CustomerRepo;

@Service
public class CustomerService {

	private static final Logger logger = LoggerFactory.getLogger(CustomerService.class);

	@Autowired
	CustomerRepo customerRepo;

	private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

	// 1. Register Customer

	@Transactional
	public Customer registerCustomer(Customer customer) {

		logger.info("Customer registration started");

		Customer existingCustomer = customerRepo.findByUsername(customer.getUsername());

		if (existingCustomer != null) {

			logger.warn("Registration failed : Username already exists");

			return null;
		}

		Customer existingEmail = customerRepo.findByEmail(customer.getEmail());

		if (existingEmail != null) {

			logger.warn("Registration failed : Email already exists");

			return null;
		}

		validateNewPassword(customer.getPassword());

		customer.setId(0);

		customer.setPassword(encoder.encode(customer.getPassword()));

		Customer savedCustomer = customerRepo.save(customer);

		logger.info("Customer registered successfully : ID {}", savedCustomer.getId());

		return savedCustomer;
	}

	// 2. Verify Login Credentials

	public Customer verifyLoginCred(String username, String password) {

		logger.debug("Verifying customer credentials");

		if (username == null || username.isBlank() || password == null || password.isBlank()) {

			logger.warn("Login failed : Missing credentials");

			throw new InvalidLoginException("Please enter username and password.");
		}

		Customer customer = customerRepo.findByUsername(username.trim());

		if (customer != null && password.getBytes(StandardCharsets.UTF_8).length <= 72) {

			if (encoder.matches(password, customer.getPassword())) {

				logger.info("Credentials verified successfully : Customer ID {}", customer.getId());

				return customer;
			}
		}

		logger.warn("Login verification failed : Invalid credentials");

		throw new InvalidLoginException("Invalid username or password.");
	}

	// 3. Update Customer Profile

	@Transactional
	public Customer updateProfile(int id, String name, String email, String mobile, String username) {

		logger.info("Profile update requested : Customer ID {}", id);

		Customer customer = customerRepo.findByIdForUpdate(id);

		if (customer == null) {

			logger.warn("Customer not found : ID {}", id);

			throw new CustomerNotFoundException("Customer not found.");
		}

		if (name == null || name.isBlank() || email == null || email.isBlank() || mobile == null || mobile.isBlank()
				|| username == null || username.isBlank()) {

			logger.warn("Profile update failed : Missing details");

			throw new IllegalArgumentException("Please enter all details.");
		}

		name = name.trim();
		email = email.trim();
		mobile = mobile.trim();
		username = username.trim();

		if (name.length() > 255 || email.length() > 255 || username.length() > 255) {

			throw new IllegalArgumentException("Profile details are too long.");
		}

		if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

			logger.warn("Profile update failed : Invalid email");

			throw new IllegalArgumentException("Enter a valid email address.");
		}

		if (!mobile.matches("[0-9]{10}")) {

			logger.warn("Profile update failed : Invalid mobile number");

			throw new IllegalArgumentException("Enter a valid 10-digit mobile number.");
		}

		Customer existingUsername = customerRepo.findByUsername(username);

		if (existingUsername != null && existingUsername.getId() != id) {

			logger.warn("Profile update failed : Duplicate username");

			throw new IllegalArgumentException("Username already exists.");
		}

		Customer existingEmail = customerRepo.findByEmail(email);

		if (existingEmail != null && existingEmail.getId() != id) {

			logger.warn("Profile update failed : Duplicate email");

			throw new IllegalArgumentException("Email already exists.");
		}

		customer.setName(name);
		customer.setEmail(email);
		customer.setMobile(mobile);
		customer.setUsername(username);

		Customer updatedCustomer = customerRepo.save(customer);

		logger.info("Profile updated successfully : Customer ID {}", id);

		return updatedCustomer;
	}

	// 4. Change Password

	@Transactional
	public void changePassword(int customerId, String oldPassword, String newPassword, String confirmPassword) {

		logger.info("Password change requested : Customer ID {}", customerId);

		Customer customer = customerRepo.findByIdForUpdate(customerId);

		if (customer == null) {

			logger.warn("Customer not found : ID {}", customerId);

			throw new CustomerNotFoundException("Customer not found.");
		}

		if (oldPassword == null || oldPassword.isBlank() || newPassword == null || newPassword.isBlank()
				|| confirmPassword == null || confirmPassword.isBlank()) {

			logger.warn("Password change failed : Missing fields");

			throw new InvalidPasswordException("Please enter all password details.");
		}

		// Verify Current Password

		if (oldPassword.getBytes(StandardCharsets.UTF_8).length > 72
				|| !encoder.matches(oldPassword, customer.getPassword())) {

			logger.warn("Password change failed : Incorrect old password");

			throw new InvalidPasswordException("Current password is incorrect.");
		}

		validateNewPassword(newPassword);

		// Check Confirmation

		if (!newPassword.equals(confirmPassword)) {

			logger.warn("Password change failed : Password mismatch");

			throw new InvalidPasswordException("New password and confirm password do not match.");
		}

		// Prevent Reusing Current Password

		if (encoder.matches(newPassword, customer.getPassword())) {

			logger.warn("Password change failed : Same password");

			throw new InvalidPasswordException("New password must be different from the current password.");
		}

		customer.setPassword(encoder.encode(newPassword));

		customerRepo.save(customer);

		logger.info("Password updated : Customer ID {}", customerId);
	}

	// 5. Validate New Password

	private void validateNewPassword(String password) {

		if (password == null || password.isBlank() || password.length() < 8) {

			logger.warn("Password validation failed : Password too short");

			throw new InvalidPasswordException("Password must contain at least 8 characters.");
		}

		if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

			logger.warn("Password validation failed : Password too long");

			throw new InvalidPasswordException("Password must not exceed 72 UTF-8 bytes.");
		}
	}

}