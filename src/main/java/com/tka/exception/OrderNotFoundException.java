package com.tka.exception;

public class OrderNotFoundException extends AmzBusinessException {

	public OrderNotFoundException(String message) {

		super(message);
	}
}