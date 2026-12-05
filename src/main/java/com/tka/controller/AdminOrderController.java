package com.tka.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.tka.model.Customer;
import com.tka.model.PurchaseOrder;

import com.tka.service.ShoppingService;

import jakarta.servlet.http.HttpSession;

@Controller
public class AdminOrderController {

	private static final Logger logger = LoggerFactory.getLogger(AdminOrderController.class);

	@Autowired
	ShoppingService shoppingService;

	// 1. Display Administrator Order Management Page

	@GetMapping("/admin/orders")
	public String getAdminOrders(

			@RequestParam(name = "status", defaultValue = "ALL") String status,

			HttpSession session, Model model) {

		Customer customer = (Customer) session.getAttribute("loggedUser");

		if (customer == null) {

			return "redirect:/login-page";
		}

		// Service Also Verifies Administrator Access

		List<PurchaseOrder> allOrders = shoppingService.getAdminOrders(customer.getId());

		status = status.trim().toUpperCase(Locale.ROOT);

		if (!List.of("ALL", "PLACED", "SHIPPED", "DELIVERED", "CANCELLED").contains(status)) {

			status = "ALL";
		}

		int placedCount = 0;
		int shippedCount = 0;
		int deliveredCount = 0;
		int cancelledCount = 0;

		List<PurchaseOrder> filteredOrders = new ArrayList<>();

		for (PurchaseOrder order : allOrders) {

			// Count Orders By Status

			if ("PLACED".equals(order.getStatus())) {

				placedCount++;

			} else if ("SHIPPED".equals(order.getStatus())) {

				shippedCount++;

			} else if ("DELIVERED".equals(order.getStatus())) {

				deliveredCount++;

			} else if ("CANCELLED".equals(order.getStatus())) {

				cancelledCount++;
			}

			// Filter Orders According To Selected Status

			if ("ALL".equals(status) || status.equals(order.getStatus())) {

				filteredOrders.add(order);
			}
		}

		model.addAttribute("orders", filteredOrders);
		model.addAttribute("selectedStatus", status);

		model.addAttribute("totalOrders", allOrders.size());

		model.addAttribute("placedCount", placedCount);
		model.addAttribute("shippedCount", shippedCount);
		model.addAttribute("deliveredCount", deliveredCount);
		model.addAttribute("cancelledCount", cancelledCount);

		model.addAttribute("filteredCount", filteredOrders.size());

		logger.debug("Administrator order management page opened");

		return "admin-orders";
	}

	// 2. Update Order Status

	@PostMapping("/admin/update-order-status")
	public String updateOrderStatus(

			@RequestParam("orderId") int orderId,

			@RequestParam("newStatus") String newStatus,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = (Customer) session.getAttribute("loggedUser");

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			PurchaseOrder order = shoppingService.updateOrderStatus(customer.getId(), orderId, newStatus);

			redirectAttributes.addFlashAttribute("success",
					"Order #" + order.getId() + " marked as " + order.getStatus() + " successfully !!!");

		} catch (IllegalArgumentException e) {

			logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

			redirectAttributes.addFlashAttribute("error", e.getMessage());
		}

		return "redirect:/admin/orders";
	}

}