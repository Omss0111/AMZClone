package com.tka.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.tka.model.Customer;
import com.tka.service.ProductService;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalControllerAdvice {

	@Autowired
	ProductService productService;

	@ModelAttribute("isAdmin")
	public boolean checkAdmin(HttpSession session) {

		Customer customer = (Customer) session.getAttribute("loggedUser");

		if (customer == null) {

			return false;
		}

		return productService.isAdmin(customer.getId());
	}

}