package com.tka.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;

@Controller
public class AMZController {

	private static final Logger logger = LoggerFactory.getLogger(AMZController.class);

	// 1. Index Page

	@GetMapping("/")
	public String getIndexPage() {

		return "index";
	}

	// 2. Login Page

	@GetMapping("/login-page")
	public String getLoginPage(HttpSession session) {

		if (session.getAttribute("loggedUser") != null) {

			return "redirect:/home";
		}

		return "login";
	}

	// 3. Registration Page

	@GetMapping("/register-page")
	public String getRegisterPage(HttpSession session) {

		if (session.getAttribute("loggedUser") != null) {

			return "redirect:/home";
		}

		return "register";
	}

	// 4. Home Page

	@GetMapping("/home")
	public String getHomePage(HttpSession session) {

		if (session.getAttribute("loggedUser") == null) {

			logger.warn("Unauthorized attempt to access home page");

			return "redirect:/login-page";
		}

		logger.debug("Home page accessed");

		return "home";
	}

	// 5. Profile Page

	@GetMapping("/profile")
	public String getProfilePage(HttpSession session) {

		if (session.getAttribute("loggedUser") == null) {

			logger.warn("Unauthorized attempt to access profile page");

			return "redirect:/login-page";
		}

		logger.debug("Profile page accessed");

		return "profile";
	}

}