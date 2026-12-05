package com.tka.exception;

public class ProductNotFoundException extends AmzBusinessException {

	public ProductNotFoundException(String message) {

		super(message);
	}
}