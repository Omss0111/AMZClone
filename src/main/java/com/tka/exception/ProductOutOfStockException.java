package com.tka.exception;

public class ProductOutOfStockException extends AmzBusinessException {

	public ProductOutOfStockException(String message) {

		super(message);
	}
}