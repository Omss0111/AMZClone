package com.tka.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	// 1. Handle Custom Business Exceptions

	@ExceptionHandler(AmzBusinessException.class)
	public ModelAndView handleBusinessException(AmzBusinessException e) {

		HttpStatus status = HttpStatus.BAD_REQUEST;

		if (e instanceof ProductNotFoundException || e instanceof CustomerNotFoundException
				|| e instanceof OrderNotFoundException) {

			status = HttpStatus.NOT_FOUND;

		} else if (e instanceof InvalidLoginException) {

			status = HttpStatus.UNAUTHORIZED;

		} else if (e instanceof ProductOutOfStockException || e instanceof OrderCancellationException) {

			status = HttpStatus.CONFLICT;
		}

		logger.warn("Handled by GlobalExceptionHandler : {} : {}", e.getClass().getSimpleName(), e.getMessage());

		return createErrorPage(status, status.getReasonPhrase(), e.getMessage());
	}

	// 2. Handle HTTP Status Exceptions

	@ExceptionHandler(ResponseStatusException.class)
	public ModelAndView handleResponseStatusException(ResponseStatusException e, HttpServletResponse response) {

		HttpStatusCode status = e.getStatusCode();

		String title;
		String message;

		// 401 Unauthorized

		if (status.value() == 401) {

			title = "Unauthorized";

			message = "Please login to access this page.";
		}

		// 403 Forbidden

		else if (status.value() == 403) {

			title = "Access Denied";

			message = "You do not have permission to access this page.";
		}

		// 404 Not Found

		else if (status.value() == 404) {

			title = "Not Found";

			message = "The requested resource was not found.";
		}

		// 400 Bad Request

		else if (status.value() == 400) {

			title = "Bad Request";

			message = "Please check your request and try again.";
		}

		// Other HTTP Exceptions

		else {

			title = "Request Failed";

			message = "Unable to complete your request. Please try again.";
		}

		// Preserve HTTP Exception Headers

		e.getHeaders().forEach((name, values) -> {

			for (String value : values) {

				response.addHeader(name, value);
			}
		});

		logger.warn("HTTP exception handled : Status {}, {}", status.value(), title);

		return createErrorPage(status, title, message);
	}

	// 3. Create Common Error Page

	private ModelAndView createErrorPage(HttpStatusCode status, String title, String message) {

		ModelAndView modelAndView = new ModelAndView("business-error");

		modelAndView.setStatus(status);

		modelAndView.addObject("statusCode", status.value());

		modelAndView.addObject("errorTitle", title);

		modelAndView.addObject("errorMessage", message);

		return modelAndView;
	}

}