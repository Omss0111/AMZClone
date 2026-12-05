package com.tka.exception;

public class CustomerNotFoundException extends AmzBusinessException {

	public CustomerNotFoundException(String message) {

		super(message);
	}
}