package com.tka.exception;

public class InvalidLoginException extends AmzBusinessException {

	public InvalidLoginException(String message) {

		super(message);
	}
}