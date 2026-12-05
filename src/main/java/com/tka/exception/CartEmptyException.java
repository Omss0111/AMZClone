package com.tka.exception;

public class CartEmptyException extends AmzBusinessException {

	public CartEmptyException(String message) {

		super(message);
	}
}