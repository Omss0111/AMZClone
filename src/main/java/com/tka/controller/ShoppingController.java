package com.tka.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.tka.exception.CustomerNotFoundException;

import com.tka.model.CartItem;
import com.tka.model.Customer;
import com.tka.model.PurchaseOrder;

import com.tka.service.ShoppingService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ShoppingController {

	private static final Logger logger = LoggerFactory.getLogger(ShoppingController.class);

	@Autowired
	ShoppingService shoppingService;

	// 1. Display Cart

	@GetMapping("/cart")
	public String getCartPage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			List<CartItem> cartItems = shoppingService.getCartItems(customer.getId());

			int totalQuantity = 0;

			for (CartItem item : cartItems) {

				totalQuantity += item.getQuantity();
			}

			model.addAttribute("cartItems", cartItems);

			model.addAttribute("totalAmount", shoppingService.calculateTotal(cartItems));

			model.addAttribute("totalQuantity", totalQuantity);

			model.addAttribute("productCount", cartItems.size());

			return "cart";

		} catch (IllegalArgumentException e) {

			return handleShoppingFailure(e, session, redirectAttributes, "redirect:/products");
		}
	}

	// 2. Add Product To Cart

	@PostMapping("/add-to-cart")
	public String addToCart(

			@RequestParam("productId") int productId,

			@RequestParam(name = "quantity", defaultValue = "1") int quantity,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			shoppingService.addToCart(customer.getId(), productId, quantity);

			redirectAttributes.addFlashAttribute("success", "Product added to cart successfully !!!");

		} catch (IllegalArgumentException e) {

			return handleShoppingFailure(e, session, redirectAttributes, "redirect:/products");
		}

		return "redirect:/products";
	}

	// 3. Update Cart Quantity

	@PostMapping("/update-cart")
	public String updateCart(

			@RequestParam("cartId") int cartId,

			@RequestParam("quantity") int quantity,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			shoppingService.updateQuantity(customer.getId(), cartId, quantity);

			redirectAttributes.addFlashAttribute("success", "Cart quantity updated successfully !!!");

		} catch (IllegalArgumentException e) {

			return handleShoppingFailure(e, session, redirectAttributes, "redirect:/cart");
		}

		return "redirect:/cart";
	}

	// 4. Remove Product From Cart

	@PostMapping("/remove-from-cart")
	public String removeFromCart(

			@RequestParam("cartId") int cartId,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			shoppingService.removeFromCart(customer.getId(), cartId);

			redirectAttributes.addFlashAttribute("success", "Product removed from cart successfully !!!");

		} catch (IllegalArgumentException e) {

			return handleShoppingFailure(e, session, redirectAttributes, "redirect:/cart");
		}

		return "redirect:/cart";
	}

	// 5. Buy Now

	@PostMapping("/buy-now")
	public String buyNow(

			@RequestParam("productId") int productId,

			HttpSession session) {

		if (getLoggedUser(session) == null) {

			return "redirect:/login-page";
		}

		return "redirect:/checkout?productId=" + productId;
	}

	// 6. Checkout Page

	@GetMapping("/checkout")
	public String getCheckoutPage(

			@RequestParam(name = "productId", required = false) Integer productId,

			HttpSession session, Model model, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			List<CartItem> items = shoppingService.getCheckoutItems(customer.getId(), productId);

			model.addAttribute("items", items);

			model.addAttribute("productId", productId);

			model.addAttribute("totalAmount", shoppingService.calculateTotal(items));

			return "checkout";

		} catch (IllegalArgumentException e) {

			String redirectPath;

			if (productId == null) {

				redirectPath = "redirect:/cart";

			} else {

				redirectPath = "redirect:/products";
			}

			return handleShoppingFailure(e, session, redirectAttributes, redirectPath);
		}
	}

	// 7. Place Order

	@PostMapping("/place-order")
	public String placeOrder(

			@RequestParam(name = "productId", required = false) Integer productId,

			@RequestParam("address") String address,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			PurchaseOrder order = shoppingService.placeOrder(customer.getId(), productId, address);

			redirectAttributes.addFlashAttribute("success",
					"Order placed successfully !!! Order ID : " + order.getId());

			return "redirect:/orders";

		} catch (IllegalArgumentException e) {

			String redirectPath;

			if (productId != null) {

				redirectPath = "redirect:/checkout?productId=" + productId;

			} else {

				redirectPath = "redirect:/cart";
			}

			return handleShoppingFailure(e, session, redirectAttributes, redirectPath);
		}
	}

	// 8. Customer Orders

	@GetMapping("/orders")
	public String getOrders(HttpSession session, Model model) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		List<PurchaseOrder> orders = shoppingService.getOrders(customer.getId());

		model.addAttribute("orders", orders);

		return "orders";
	}

	// 9. Cancel Order

	@PostMapping("/cancel-order")
	public String cancelOrder(

			@RequestParam("orderId") int orderId,

			HttpSession session, RedirectAttributes redirectAttributes) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		try {

			shoppingService.cancelOrder(customer.getId(), orderId);

			redirectAttributes.addFlashAttribute("success", "Order cancelled successfully !!!");

		} catch (IllegalArgumentException e) {

			return handleShoppingFailure(e, session, redirectAttributes, "redirect:/orders");
		}

		return "redirect:/orders";
	}

	// 10. Handle Shopping Exceptions

	private String handleShoppingFailure(IllegalArgumentException e, HttpSession session,
			RedirectAttributes redirectAttributes, String redirectPath) {

		logger.warn("{} : {}", e.getClass().getSimpleName(), e.getMessage());

		if (e instanceof CustomerNotFoundException) {

			session.invalidate();

			redirectAttributes.addFlashAttribute("msg", "Customer account not found. Please login again.");

			return "redirect:/login-page";
		}

		redirectAttributes.addFlashAttribute("error", e.getMessage());

		return redirectPath;
	}

	// 11. Get Logged In Customer

	private Customer getLoggedUser(HttpSession session) {

		return (Customer) session.getAttribute("loggedUser");
	}

}