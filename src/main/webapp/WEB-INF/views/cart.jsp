<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

			<!DOCTYPE html>
			<html>

			<head>

				<meta charset="UTF-8">

				<meta name="viewport" content="width=device-width, initial-scale=1.0">

				<title>My Cart | AMZ Kart</title>

				<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

			</head>

			<body>

				<%@ include file="shop-nav.jspf" %>

					<main class="container">

						<h1 class="section-title">
							My Shopping Cart
						</h1>

						<p class="section-description">
							Manage your products before placing an order.
						</p>


						<!-- Success Message -->

						<c:if test="${not empty success}">

							<div class="success-message">
								<c:out value="${success}" />
							</div>

						</c:if>


						<!-- Error Message -->

						<c:if test="${not empty error}">

							<div class="error-message">
								<c:out value="${error}" />
							</div>

						</c:if>


						<!-- Empty Cart -->

						<c:if test="${empty cartItems}">

							<div class="cart-empty-box">

								<div class="cart-empty-icon">
									🛒
								</div>

								<h2>Your Cart Is Empty</h2>

								<p>
									You haven't added any products to your cart.
								</p>

								<a href="${pageContext.request.contextPath}/products" class="btn">

									Continue Shopping

								</a>

							</div>

						</c:if>


						<!-- Cart Contains Products -->

						<c:if test="${not empty cartItems}">

							<c:set var="checkoutAllowed" value="${true}" />

							<div class="shopping-cart-layout">


								<!-- Left Side : Cart Products -->

								<div class="shopping-cart-items">

									<div class="cart-heading-row">

										<h2>Shopping Cart</h2>

										<p>${productCount} products</p>

									</div>


									<c:forEach var="item" items="${cartItems}">

										<div class="shopping-cart-item">


											<!-- Product Image -->

											<div class="shopping-cart-image">

												<c:choose>

													<c:when test="${not empty item.product.imageUrl}">

														<img src="<c:out value='${item.product.imageUrl}'/>"
															alt="<c:out value='${item.product.name}'/>"
															referrerpolicy="no-referrer">

													</c:when>

													<c:when test="${not empty item.product.imageType}">

														<img src="${pageContext.request.contextPath}/product-image/${item.productId}"
															alt="<c:out value='${item.product.name}'/>">

													</c:when>

													<c:otherwise>

														<span>📦</span>

													</c:otherwise>

												</c:choose>

											</div>


											<!-- Product Details -->

											<div class="shopping-cart-details">

												<p class="product-category">

													<c:out value="${item.product.category}" />

												</p>

												<h3>

													<c:out value="${item.product.name}" />

												</h3>

												<p class="product-description">

													<c:out value="${item.product.description}" />

												</p>

												<p class="cart-unit-price">

													Unit Price:
													₹
													<fmt:formatNumber value="${item.product.price}"
														pattern="#,##0.00" />

												</p>


												<!-- Stock Information -->

												<c:choose>

													<c:when test="${item.product.quantity > 0}">

														<p class="stock">
															Available Stock:
															${item.product.quantity}
														</p>

													</c:when>

													<c:otherwise>

														<p class="out-of-stock">
															Product Out Of Stock
														</p>

													</c:otherwise>

												</c:choose>


												<!-- Insufficient Stock Warning -->

												<c:if test="${item.quantity > item.product.quantity
                                             or item.quantity < 1}">

													<c:set var="checkoutAllowed" value="${false}" />

													<p class="cart-stock-warning">

														Selected quantity is unavailable.
														Please reduce the quantity or
														remove this product.

													</p>

												</c:if>


												<!-- Quantity Controls -->

												<div class="cart-quantity-section">

													<span>Quantity:</span>

													<div class="cart-quantity-control">


														<!-- Decrease Quantity -->

														<form action="${pageContext.request.contextPath}/update-cart"
															method="post">

															<input type="hidden" name="cartId" value="${item.id}">

															<input type="hidden" name="quantity"
																value="${item.quantity - 1}">

															<button type="submit" class="quantity-btn"
																aria-label="Decrease quantity" ${item.quantity <=1
																? 'disabled' : '' }>

																−

															</button>

														</form>


														<!-- Current Quantity -->

														<span class="cart-quantity-value">

															${item.quantity}

														</span>


														<!-- Increase Quantity -->

														<form action="${pageContext.request.contextPath}/update-cart"
															method="post">

															<input type="hidden" name="cartId" value="${item.id}">

															<input type="hidden" name="quantity"
																value="${item.quantity + 1}">

															<button type="submit" class="quantity-btn"
																aria-label="Increase quantity" ${item.quantity>=
																item.product.quantity ? 'disabled' : ''}>

																+

															</button>

														</form>

													</div>

												</div>


												<!-- Manual Quantity Update -->

												<c:if test="${item.product.quantity > 0}">

													<form action="${pageContext.request.contextPath}/update-cart"
														method="post" class="cart-manual-quantity">

														<input type="hidden" name="cartId" value="${item.id}">

														<input type="number" name="quantity"
															aria-label="Product quantity" value="${item.quantity}"
															min="1" max="${item.product.quantity}" required>

														<button type="submit" class="cart-update-btn">

															Update

														</button>

													</form>

												</c:if>


												<!-- Remove Product -->

												<form action="${pageContext.request.contextPath}/remove-from-cart"
													method="post"
													onsubmit="return confirm('Remove this product from your cart?');">

													<input type="hidden" name="cartId" value="${item.id}">

													<button type="submit" class="cart-remove-btn">

														Remove Product

													</button>

												</form>

											</div>


											<!-- Individual Product Total -->

											<div class="cart-item-total">

												<p>Subtotal</p>

												<h3>

													₹
													<fmt:formatNumber value="${item.subtotal}" pattern="#,##0.00" />

												</h3>

												<small>

													${item.quantity} ×
													₹
													<fmt:formatNumber value="${item.product.price}"
														pattern="#,##0.00" />

												</small>

											</div>

										</div>

									</c:forEach>


									<!-- Continue Shopping -->

									<a href="${pageContext.request.contextPath}/products" class="btn btn-secondary">

										Continue Shopping

									</a>

								</div>


								<!-- Right Side : Order Summary -->

								<aside class="cart-order-summary">

									<h2>Order Summary</h2>

									<div class="cart-summary-row">

										<span>Unique Products</span>

										<strong>${productCount}</strong>

									</div>

									<div class="cart-summary-row">

										<span>Total Quantity</span>

										<strong>${totalQuantity}</strong>

									</div>

									<div class="cart-summary-row">

										<span>Subtotal</span>

										<strong>

											₹
											<fmt:formatNumber value="${totalAmount}" pattern="#,##0.00" />

										</strong>

									</div>

									<div class="cart-summary-row">

										<span>Delivery Charges</span>

										<strong class="free-delivery">

											FREE

										</strong>

									</div>

									<hr>

									<div class="cart-summary-row cart-grand-total">

										<span>Total Amount</span>

										<strong>

											₹
											<fmt:formatNumber value="${totalAmount}" pattern="#,##0.00" />

										</strong>

									</div>

									<c:choose>

										<c:when test="${checkoutAllowed}">

											<a href="${pageContext.request.contextPath}/checkout"
												class="btn btn-full cart-checkout-btn">

												Proceed to Checkout

											</a>

										</c:when>

										<c:otherwise>

											<p class="cart-stock-warning">

												Update or remove unavailable products
												before proceeding.

											</p>

											<button type="button" class="btn btn-full cart-checkout-btn" disabled>

												Proceed to Checkout

											</button>

										</c:otherwise>

									</c:choose>

									<p class="cart-payment-info">

										Cash on Delivery Available

									</p>

								</aside>

							</div>

						</c:if>

					</main>


					<footer class="footer">

						<p>
							&copy; 2026 AMZ Kart. All Rights Reserved.
						</p>

					</footer>

			</body>

			</html>