package com.tka.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.tka.exception.CustomerNotFoundException;
import com.tka.exception.InvalidLoginException;

import com.tka.model.Customer;
import com.tka.service.CustomerService;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CustomerController {

	private static final Logger logger = LoggerFactory.getLogger(CustomerController.class);

	@Autowired
	CustomerService customerService;

	// 1. Register Customer

	@PostMapping("/register-customer")
	public String registerCustomer(

			@ModelAttribute Customer customer,

			@RequestParam(name = "confirmPassword", required = false) String confirmPassword,

			Model model) {

		logger.info("Customer registration request received");

		if (!StringUtils.hasText(customer.getName()) || !StringUtils.hasText(customer.getEmail())
				|| !StringUtils.hasText(customer.getMobile()) || !StringUtils.hasText(customer.getUsername())
				|| !StringUtils.hasText(customer.getPassword()) || !StringUtils.hasText(confirmPassword)) {

			model.addAttribute("error", "Please enter all details.");

			return "register";
		}

		customer.setName(customer.getName().trim());
		customer.setEmail(customer.getEmail().trim());
		customer.setMobile(customer.getMobile().trim());
		customer.setUsername(customer.getUsername().trim());

		if (customer.getName().length() > 255 || customer.getEmail().length() > 255
				|| customer.getUsername().length() > 255) {

			model.addAttribute("error", "Customer details are too long.");

			return "register";
		}

		if (!customer.getEmail().matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

			model.addAttribute("error", "Enter a valid email address.");

			return "register";
		}

		if (!customer.getMobile().matches("[0-9]{10}")) {

			model.addAttribute("error", "Enter a valid 10-digit mobile number.");

			return "register";
		}

		if (customer.getPassword().length() < 8) {

			model.addAttribute("error", "Password must contain at least 8 characters.");

			return "register";
		}

		if (!customer.getPassword().equals(confirmPassword)) {

			model.addAttribute("error", "Password and confirm password do not match.");

			return "register";
		}

		try {

			Customer savedCustomer = customerService.registerCustomer(customer);

			if (savedCustomer != null) {

				model.addAttribute("success", "Registration successful !!! Please login.");

				return "login";
			}

			model.addAttribute("error", "Username or email already exists.");

		} catch (IllegalArgumentException e) {

			logger.warn("{} : Registration validation failed", e.getClass().getSimpleName());

			model.addAttribute("error", e.getMessage());

		} catch (DataIntegrityViolationException e) {

			logger.warn("Registration database constraint violation");

			model.addAttribute("error", "Registration failed. Username or email may already exist.");
		}

		return "register";
	}

	// 2. Verify Login Credentials

	@PostMapping("/verify-login")
	public String verifyLoginCred(

			@RequestParam(name = "username", required = false) String username,

			@RequestParam(name = "password", required = false) String password,

			Model model, HttpSession session, HttpServletRequest request, RedirectAttributes redirectAttributes) {

		try {

			Customer customer = customerService.verifyLoginCred(username, password);

			// Renew Session ID

			request.changeSessionId();

			// Store Customer Details Without Password

			Customer loggedUser = new Customer();

			loggedUser.setId(customer.getId());
			loggedUser.setName(customer.getName());
			loggedUser.setEmail(customer.getEmail());
			loggedUser.setMobile(customer.getMobile());
			loggedUser.setUsername(customer.getUsername());

			session.setAttribute("loggedUser", loggedUser);

			redirectAttributes.addFlashAttribute("msg", "Login successful !!!");

			logger.info("Customer logged in : ID {}", customer.getId());

			return "redirect:/home";

		} catch (InvalidLoginException e) {

			logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

			model.addAttribute("msg", e.getMessage());

			return "login";
		}
	}

	// 3. Update Customer Profile

	@PostMapping("/update-profile")
	public String updateProfile(

			@RequestParam("name") String name,

			@RequestParam("email") String email,

			@RequestParam("mobile") String mobile,

			@RequestParam("username") String username,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer loggedUser = (Customer) session.getAttribute("loggedUser");

		if (loggedUser == null) {

			return "redirect:/login-page";
		}

		try {

			Customer updatedCustomer = customerService.updateProfile(loggedUser.getId(), name, email, mobile, username);

			loggedUser.setName(updatedCustomer.getName());
			loggedUser.setEmail(updatedCustomer.getEmail());
			loggedUser.setMobile(updatedCustomer.getMobile());
			loggedUser.setUsername(updatedCustomer.getUsername());

			session.setAttribute("loggedUser", loggedUser);

			redirectAttributes.addFlashAttribute("success", "Profile updated successfully !!!");

		} catch (CustomerNotFoundException e) {

			logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

			session.invalidate();

			redirectAttributes.addFlashAttribute("msg", "Customer account not found. Please login again.");

			return "redirect:/login-page";

		} catch (IllegalArgumentException e) {

			logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

			redirectAttributes.addFlashAttribute("error", e.getMessage());

			redirectAttributes.addFlashAttribute("profileSection", "edit");

		} catch (DataIntegrityViolationException e) {

			logger.warn("Profile database constraint violation");

			redirectAttributes.addFlashAttribute("error",
					"Unable to update profile. Username or email may already exist.");

			redirectAttributes.addFlashAttribute("profileSection", "edit");
		}

		return "redirect:/profile";
	}

	// 4. Change Password

	@PostMapping("/change-password")
	public String changePassword(

			@RequestParam(name = "oldPassword", required = false) String oldPassword,

			@RequestParam(name = "newPassword", required = false) String newPassword,

			@RequestParam(name = "confirmPassword", required = false) String confirmPassword,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer loggedUser = (Customer) session.getAttribute("loggedUser");

		if (loggedUser == null) {

			logger.warn("Unauthorized password change request");

			return "redirect:/login-page";
		}

		try {

			customerService.changePassword(loggedUser.getId(), oldPassword, newPassword, confirmPassword);

			logger.info("Password change successful : Customer ID {}", loggedUser.getId());

			session.invalidate();

			redirectAttributes.addFlashAttribute("success",
					"Password changed successfully !!! Please login with your new password.");

			return "redirect:/login-page";

		} catch (CustomerNotFoundException e) {

			logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

			session.invalidate();

			redirectAttributes.addFlashAttribute("msg", "Customer account not found. Please login again.");

			return "redirect:/login-page";

		} catch (IllegalArgumentException e) {

			logger.warn("{} : Password change rejected", e.getClass().getSimpleName());

			redirectAttributes.addFlashAttribute("error", e.getMessage());

			redirectAttributes.addFlashAttribute("profileSection", "password");

			return "redirect:/profile";
		}
	}

	// 5. Logout

	@PostMapping("/logout")
	public String logout(HttpSession session) {

		Customer loggedUser = (Customer) session.getAttribute("loggedUser");

		if (loggedUser != null) {

			logger.info("Customer logged out : ID {}", loggedUser.getId());
		}

		session.invalidate();

		return "redirect:/login-page";
	}

}