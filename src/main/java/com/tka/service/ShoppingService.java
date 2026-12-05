package com.tka.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tka.exception.ProductNotFoundException;
import com.tka.exception.CustomerNotFoundException;
import com.tka.exception.CartEmptyException;
import com.tka.exception.InvalidQuantityException;
import com.tka.exception.ProductOutOfStockException;
import com.tka.exception.OrderNotFoundException;
import com.tka.exception.OrderCancellationException;

import com.tka.model.CartItem;
import com.tka.model.OrderItem;
import com.tka.model.Product;
import com.tka.model.PurchaseOrder;

import com.tka.repo.CartRepo;
import com.tka.repo.CustomerRepo;
import com.tka.repo.OrderRepo;
import com.tka.repo.ProductRepo;

@Service
public class ShoppingService {

	private static final Logger logger = LoggerFactory.getLogger(ShoppingService.class);

	@Autowired
	CartRepo cartRepo;

	@Autowired
	ProductRepo productRepo;

	@Autowired
	OrderRepo orderRepo;

	@Autowired
	CustomerRepo customerRepo;

	@Autowired
	PaymentService paymentService;

	@Autowired
	ProductService productService;

	// 1. Add One Product To Cart

	@Transactional
	public void addToCart(int customerId, int productId) {

		addToCart(customerId, productId, 1);
	}

	// 2. Add Product With Requested Quantity

	@Transactional
	public void addToCart(int customerId, int productId, int quantity) {

		logger.info("Add to cart : Customer {}, Product {}, Quantity {}", customerId, productId, quantity);

		lockCustomer(customerId);

		validateQuantity(quantity);

		Product product = findRequiredProduct(productId);

		validateStock(product, quantity);

		CartItem item = cartRepo.findByCustomerIdAndProductId(customerId, productId);

		if (item == null) {

			item = new CartItem();

			item.setCustomerId(customerId);
			item.setProductId(productId);
			item.setQuantity(quantity);

		} else {

			if (quantity > product.getQuantity() - item.getQuantity()) {

				logger.warn("Requested quantity exceeds available stock");

				throw new ProductOutOfStockException(
						"Product Out Of Stock. Maximum available stock is " + product.getQuantity() + ".");
			}

			item.setQuantity(item.getQuantity() + quantity);
		}

		cartRepo.save(item);

		logger.info("Cart saved : Product ID {}, Quantity {}", productId, item.getQuantity());
	}

	// 3. Get Customer Cart Items

	@Transactional(readOnly = true)
	public List<CartItem> getCartItems(int customerId) {

		logger.debug("Fetching cart : Customer ID {}", customerId);

		List<CartItem> items = cartRepo.findByCustomerIdOrderByProductIdAsc(customerId);

		for (CartItem item : items) {

			Product product = findRequiredProduct(item.getProductId());

			item.setProduct(product);
		}

		return items;
	}

	// 4. Update Cart Quantity

	@Transactional
	public void updateQuantity(int customerId, int cartId, int quantity) {

		logger.info("Update cart : Cart ID {}, Quantity {}", cartId, quantity);

		lockCustomer(customerId);

		CartItem item = cartRepo.findByIdAndCustomerId(cartId, customerId);

		if (item == null) {

			logger.warn("Cart item not found or access denied");

			throw new IllegalArgumentException("Cart item not found.");
		}

		validateQuantity(quantity);

		Product product = findRequiredProduct(item.getProductId());

		validateStock(product, quantity);

		item.setQuantity(quantity);

		cartRepo.save(item);

		logger.info("Cart quantity updated : Cart ID {}, Quantity {}", cartId, quantity);
	}

	// 5. Remove Product From Cart

	@Transactional
	public void removeFromCart(int customerId, int cartId) {

		logger.info("Remove cart item : ID {}", cartId);

		lockCustomer(customerId);

		CartItem item = cartRepo.findByIdAndCustomerId(cartId, customerId);

		if (item == null) {

			logger.warn("Cart item not found or access denied");

			throw new IllegalArgumentException("Cart item not found.");
		}

		cartRepo.delete(item);

		logger.info("Cart item removed : ID {}", cartId);
	}

	// 6. Calculate Total Amount

	public BigDecimal calculateTotal(List<CartItem> items) {

		BigDecimal total = BigDecimal.ZERO;

		for (CartItem item : items) {

			total = total.add(item.getSubtotal());
		}

		logger.debug("Total cart amount : {}", total);

		return total;
	}

	// 7. Get Items For Checkout

	@Transactional(readOnly = true)
	public List<CartItem> getCheckoutItems(int customerId, Integer productId) {

		logger.debug("Checkout requested : Customer ID {}", customerId);

		List<CartItem> items;

		// Checkout From Shopping Cart

		if (productId == null) {

			items = getCartItems(customerId);

			if (items.isEmpty()) {

				logger.warn("Checkout failed : Cart is empty");

				throw new CartEmptyException("Your cart is empty.");
			}

			for (CartItem item : items) {

				validateQuantity(item.getQuantity());

				validateStock(item.getProduct(), item.getQuantity());
			}

			return items;
		}

		// Checkout From Buy Now

		Product product = findRequiredProduct(productId);

		validateStock(product, 1);

		CartItem item = new CartItem();

		item.setCustomerId(customerId);
		item.setProductId(productId);
		item.setQuantity(1);
		item.setProduct(product);

		items = new ArrayList<>();

		items.add(item);

		return items;
	}

	// 8. Place Order

	@Transactional
	public PurchaseOrder placeOrder(int customerId, Integer productId, String address) {

		logger.info("Order placement started : Customer ID {}", customerId);

		lockCustomer(customerId);

		// Validate Delivery Address

		if (address == null || address.isBlank() || address.length() > 500) {

			logger.warn("Order failed : Invalid address");

			throw new IllegalArgumentException("Please enter a valid delivery address.");
		}

		List<CartItem> cartItems;

		// Order From Cart

		if (productId == null) {

			cartItems = cartRepo.findByCustomerIdOrderByProductIdAsc(customerId);

		} else {

			// Direct Buy Now Order

			CartItem item = new CartItem();

			item.setCustomerId(customerId);
			item.setProductId(productId);
			item.setQuantity(1);

			cartItems = new ArrayList<>();

			cartItems.add(item);
		}

		if (cartItems.isEmpty()) {

			logger.warn("Order failed : Cart is empty");

			throw new CartEmptyException("Your cart is empty.");
		}

		// Create New Order

		PurchaseOrder order = new PurchaseOrder();

		order.setCustomerId(customerId);
		order.setOrderDate(LocalDateTime.now());
		order.setAddress(address.trim());
		order.setStatus("PLACED");

		BigDecimal total = BigDecimal.ZERO;

		// Process All Ordered Products

		for (CartItem cartItem : cartItems) {

			Product product = productRepo.findByIdForUpdate(cartItem.getProductId());

			if (product == null) {

				logger.warn("Order failed : Product not found");

				throw new ProductNotFoundException("Product not found.");
			}

			validateQuantity(cartItem.getQuantity());

			validateStock(product, cartItem.getQuantity());

			// Save Product Details In Order History

			OrderItem orderItem = new OrderItem();

			orderItem.setProductId(product.getId());
			orderItem.setProductName(product.getName());
			orderItem.setPrice(product.getPrice());
			orderItem.setQuantity(cartItem.getQuantity());

			order.getItems().add(orderItem);

			total = total.add(orderItem.getSubtotal());

			// Reduce Available Product Stock

			product.setQuantity(product.getQuantity() - cartItem.getQuantity());

			productRepo.save(product);

			logger.debug("Stock reduced : Product {}, Remaining {}", product.getId(), product.getQuantity());
		}

		// Validate And Record COD Payment Method

		String paymentMethod = paymentService.doPayment("Cash on Delivery", total);

		order.setPaymentMethod(paymentMethod);

		order.setTotalAmount(total);

		// Save Order In Database

		PurchaseOrder savedOrder = orderRepo.save(order);

		// Clear Cart Only For Cart Checkout

		if (productId == null) {

			cartRepo.deleteAll(cartItems);

			logger.debug("Purchased cart items cleared");
		}

		logger.info("Order saved : Order ID {}, Total {}, Status {}", savedOrder.getId(), total,
				savedOrder.getStatus());

		return savedOrder;
	}

	// 9. Get Customer Orders

	@Transactional(readOnly = true)
	public List<PurchaseOrder> getOrders(int customerId) {

		logger.debug("Fetching orders : Customer ID {}", customerId);

		return orderRepo.findByCustomerIdOrderByIdDesc(customerId);
	}

	// 10. Cancel Customer Order

	@Transactional
	public void cancelOrder(int customerId, int orderId) {

		logger.info("Order cancellation requested : Customer {}, Order {}", customerId, orderId);

		lockCustomer(customerId);

		// Lock Order And Verify Customer Ownership

		PurchaseOrder order = orderRepo.findByIdAndCustomerIdForUpdate(orderId, customerId);

		if (order == null) {

			logger.warn("Order not found or access denied");

			throw new OrderNotFoundException("Order not found.");
		}

		// Already Cancelled Order

		if ("CANCELLED".equals(order.getStatus())) {

			logger.warn("Order already cancelled");

			throw new OrderCancellationException("This order is already cancelled.");
		}

		// Delivered Order Cannot Be Cancelled

		if ("DELIVERED".equals(order.getStatus())) {

			logger.warn("Delivered order cancellation rejected");

			throw new OrderCancellationException("Delivered orders cannot be cancelled.");
		}

		// Shipped Order Cannot Be Cancelled

		if ("SHIPPED".equals(order.getStatus())) {

			logger.warn("Shipped order cancellation rejected");

			throw new OrderCancellationException("Shipped orders cannot be cancelled.");
		}

		// Only PLACED Orders Can Be Cancelled

		if (!"PLACED".equals(order.getStatus())) {

			logger.warn("Order cancellation not allowed");

			throw new OrderCancellationException("This order cannot be cancelled.");
		}

		List<OrderItem> items = new ArrayList<>(order.getItems());

		items.sort(Comparator.comparingInt(OrderItem::getProductId));

		// Restore Ordered Product Stock

		for (OrderItem item : items) {

			Product product = productRepo.findByIdForUpdate(item.getProductId());

			if (product == null || item.getQuantity() <= 0) {

				logger.error("Stock restoration failed : Product ID {}", item.getProductId());

				throw new OrderCancellationException("Unable to restore product stock.");
			}

			int updatedQuantity;

			try {

				updatedQuantity = Math.addExact(product.getQuantity(), item.getQuantity());

			} catch (ArithmeticException e) {

				logger.error("Stock quantity overflow", e);

				throw new OrderCancellationException("Unable to restore product stock.");
			}

			product.setQuantity(updatedQuantity);

			productRepo.save(product);

			logger.info("Stock restored : Product ID {}, Quantity {}", product.getId(), updatedQuantity);
		}

		order.setStatus("CANCELLED");

		orderRepo.save(order);

		logger.info("Order marked cancelled : ID {}", orderId);
	}

	// 11. Get All Orders For Administrator

	@Transactional(readOnly = true)
	public List<PurchaseOrder> getAdminOrders(int adminId) {

		checkAdminAccess(adminId);

		logger.debug("Fetching all customer orders");

		return orderRepo.findAllByOrderByIdDesc();
	}

	// 12. Update Order Status By Administrator

	@Transactional
	public PurchaseOrder updateOrderStatus(int adminId, int orderId, String newStatus) {

		// Verify Administrator

		checkAdminAccess(adminId);

		logger.info("Order status update requested : Admin {}, Order {}", adminId, orderId);

		// Lock Order

		PurchaseOrder order = orderRepo.findByIdForUpdate(orderId);

		if (order == null) {

			throw new OrderNotFoundException("Order not found.");
		}

		String currentStatus = order.getStatus();

		// PLACED To SHIPPED

		if ("PLACED".equals(currentStatus) && "SHIPPED".equals(newStatus)) {

			order.setStatus("SHIPPED");

		}

		// SHIPPED To DELIVERED

		else if ("SHIPPED".equals(currentStatus) && "DELIVERED".equals(newStatus)) {

			order.setStatus("DELIVERED");

		}

		// Reject All Other Status Changes

		else {

			logger.warn("Invalid order status transition : Order ID {}", orderId);

			throw new IllegalArgumentException("This order status change is not allowed.");
		}

		PurchaseOrder updatedOrder = orderRepo.save(order);

		logger.info("Order status updated : Order {}, {} to {}", orderId, currentStatus, updatedOrder.getStatus());

		return updatedOrder;
	}

	// 13. Check Administrator Access

	private void checkAdminAccess(int customerId) {

		if (!productService.isAdmin(customerId) || !customerRepo.existsById(customerId)) {

			logger.warn("Admin order access denied : Customer ID {}", customerId);

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
		}
	}

	// 14. Find Required Product

	private Product findRequiredProduct(int productId) {

		Product product = productRepo.findById(productId).orElse(null);

		if (product == null) {

			logger.warn("Product not found : ID {}", productId);

			throw new ProductNotFoundException("Product not found.");
		}

		return product;
	}

	// 15. Validate Cart Quantity

	private void validateQuantity(int quantity) {

		if (quantity <= 0) {

			logger.warn("Invalid product quantity : {}", quantity);

			throw new InvalidQuantityException("Quantity must be at least 1.");
		}
	}

	// 16. Validate Available Stock

	private void validateStock(Product product, int quantity) {

		if (quantity > product.getQuantity()) {

			logger.warn("Insufficient stock : Product {}, Requested {}, Available {}", product.getId(), quantity,
					product.getQuantity());

			throw new ProductOutOfStockException(
					"Product Out Of Stock. Maximum available stock is " + product.getQuantity() + ".");
		}
	}

	// 17. Lock Customer

	private void lockCustomer(int customerId) {

		if (customerRepo.findByIdForUpdate(customerId) == null) {

			logger.warn("Customer not found : ID {}", customerId);

			throw new CustomerNotFoundException("Customer not found.");
		}
	}

}