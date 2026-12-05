package com.tka.service;

import java.lang.reflect.Proxy;

import com.tka.exception.CustomerNotFoundException;

import com.tka.repo.CustomerRepo;

public class CustomerExceptionCheck {

	public static void main(String[] args) {

		// 1. Create A Test Repository

		CustomerRepo testRepo = (CustomerRepo) Proxy.newProxyInstance(

				CustomerRepo.class.getClassLoader(),

				new Class<?>[] { CustomerRepo.class },

				(proxy, method, arguments) -> {

					// Simulate Missing Customer

					if ("findByIdForUpdate".equals(method.getName())) {

						return null;
					}

					throw new UnsupportedOperationException("Unexpected repository method.");
				});

		// 2. Create CustomerService

		CustomerService customerService = new CustomerService();

		// 3. Inject Test Repository

		customerService.customerRepo = testRepo;

		// 4. Test Missing Customer During Profile Update

		System.out.println("\n===== TEST 1 : PROFILE UPDATE =====");

		expectCustomerNotFound(() ->

		customerService.updateProfile(

				999999, "Test Customer", "test@example.com", "9876543210", "testuser"));

		System.out.println("TEST 1 PASSED");

		// 5. Test Missing Customer During Password Change

		System.out.println("\n===== TEST 2 : CHANGE PASSWORD =====");

		expectCustomerNotFound(() ->

		customerService.changePassword(

				999999, "Old@12345", "New@12345", "New@12345"));

		System.out.println("TEST 2 PASSED");

		// 6. Final Result

		System.out.println("\nALL CUSTOMER EXCEPTION TESTS PASSED");
	}

	// Verify Expected Exception

	private static void expectCustomerNotFound(Runnable operation) {

		try {

			operation.run();

		} catch (CustomerNotFoundException e) {

			System.out.println("Expected exception : " + e.getClass().getSimpleName());

			System.out.println("Message : " + e.getMessage());

			return;
		}

		throw new AssertionError("CustomerNotFoundException was not thrown.");
	}

}