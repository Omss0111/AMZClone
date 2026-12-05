<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

			<!DOCTYPE html>
			<html>

			<head>

				<meta charset="UTF-8">

				<meta name="viewport" content="width=device-width, initial-scale=1.0">

				<title>My Orders | AMZ Kart</title>

				<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/order-management.css">

			</head>

			<body>

				<%@ include file="shop-nav.jspf" %>

					<main class="container">

						<div class="om-page-heading">

							<div>

								<h1 class="section-title">
									My Orders
								</h1>

								<p class="section-description">

									View and track your AMZ Kart orders.

								</p>

							</div>


							<!-- Administrator Management Link -->

							<c:if test="${isAdmin}">

								<a href="${pageContext.request.contextPath}/admin/orders" class="btn btn-orange">

									Manage Customer Orders

								</a>

							</c:if>

						</div>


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


						<!-- Empty Order History -->

						<c:if test="${empty orders}">

							<div class="om-empty-orders">

								<div class="om-empty-icon">📦</div>

								<h2>No Orders Yet</h2>

								<p>

									You haven't placed any orders.

								</p>

								<a href="${pageContext.request.contextPath}/products" class="btn">

									Start Shopping

								</a>

							</div>

						</c:if>


						<!-- Order History -->

						<div class="om-order-list">

							<c:forEach var="order" items="${orders}">

								<article class="om-order-card">


									<!-- Order Header -->

									<div class="om-order-header">

										<div>

											<span>Order ID</span>

											<h3>#${order.id}</h3>

										</div>

										<div>

											<span>Order Placed On</span>

											<strong>

												<c:out value="${order.orderDate}" />

											</strong>

										</div>

										<div>

											<span>Total Amount</span>

											<strong>

												₹
												<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00" />

											</strong>

										</div>

										<div>

											<span class="om-status om-status-<c:out value='${order.status}'/>">

												<c:out value="${order.status}" />

											</span>

										</div>

									</div>


									<div class="om-order-body">


										<!-- Order Tracking -->

										<c:choose>

											<c:when test="${order.status eq 'CANCELLED'}">

												<div class="om-cancelled-banner">

													<h3>✕ Order Cancelled</h3>

													<p>

														This order has been cancelled.
														No payment is required.

													</p>

												</div>

											</c:when>

											<c:otherwise>

												<h3 class="om-tracking-heading">

													Track Your Order

												</h3>

												<div class="om-tracking">


													<!-- PLACED -->

													<div class="om-tracking-step
                                        ${order.status eq 'PLACED'
                                        or order.status eq 'SHIPPED'
                                        or order.status eq 'DELIVERED'
                                        ? 'om-step-active' : ''}">

														<div class="om-step-circle">
															1
														</div>

														<strong>Order Placed</strong>

														<small>Order confirmed</small>

													</div>


													<!-- Connector -->

													<div class="om-track-line
                                        ${order.status eq 'SHIPPED'
                                        or order.status eq 'DELIVERED'
                                        ? 'om-line-active' : ''}">
													</div>


													<!-- SHIPPED -->

													<div class="om-tracking-step
                                        ${order.status eq 'SHIPPED'
                                        or order.status eq 'DELIVERED'
                                        ? 'om-step-active' : ''}">

														<div class="om-step-circle">
															2
														</div>

														<strong>Shipped</strong>

														<small>Order dispatched</small>

													</div>


													<!-- Connector -->

													<div class="om-track-line
                                        ${order.status eq 'DELIVERED'
                                        ? 'om-line-active' : ''}">
													</div>


													<!-- DELIVERED -->

													<div class="om-tracking-step
                                        ${order.status eq 'DELIVERED'
                                        ? 'om-step-active' : ''}">

														<div class="om-step-circle">
															3
														</div>

														<strong>Delivered</strong>

														<small>Order completed</small>

													</div>

												</div>


												<!-- Current Tracking Message -->

												<div class="om-tracking-message">

													<c:choose>

														<c:when test="${order.status eq 'PLACED'}">

															Your order has been placed
															and is awaiting shipment.

														</c:when>

														<c:when test="${order.status eq 'SHIPPED'}">

															Your order has been marked as
															shipped.

														</c:when>

														<c:when test="${order.status eq 'DELIVERED'}">

															Your order has been marked as
															delivered.

														</c:when>

														<c:otherwise>

															Order status is unavailable.

														</c:otherwise>

													</c:choose>

												</div>

											</c:otherwise>

										</c:choose>


										<!-- Delivery And Payment Details -->

										<div class="om-order-info">

											<div>

												<h4>Delivery Address</h4>

												<p class="om-address">

													<c:out value="${order.address}" />

												</p>

											</div>

											<div>

												<h4>Payment Method</h4>

												<p>

													<c:out value="${order.paymentMethod}" />

												</p>

												<c:choose>

													<c:when test="${order.status eq 'CANCELLED'}">

														<p class="om-muted">

															No payment required.

														</p>

													</c:when>

													<c:when test="${order.status eq 'DELIVERED'}">

														<p class="om-muted">

															Delivery completed.
															Cash payment is not tracked separately.

														</p>

													</c:when>

													<c:otherwise>

														<p class="om-muted">

															Pay when your order is delivered.

														</p>

													</c:otherwise>

												</c:choose>

											</div>

										</div>


										<!-- Ordered Products -->

										<h3 class="om-items-heading">

											Ordered Products

										</h3>

										<div class="om-table-wrap">

											<table class="om-items-table">

												<thead>

													<tr>

														<th>Product</th>
														<th>Unit Price</th>
														<th>Quantity</th>
														<th>Subtotal</th>

													</tr>

												</thead>

												<tbody>

													<c:forEach var="item" items="${order.items}">

														<tr>

															<td>

																<c:out value="${item.productName}" />

															</td>

															<td>

																₹
																<fmt:formatNumber value="${item.price}"
																	pattern="#,##0.00" />

															</td>

															<td>

																${item.quantity}

															</td>

															<td>

																₹
																<fmt:formatNumber value="${item.subtotal}"
																	pattern="#,##0.00" />

															</td>

														</tr>

													</c:forEach>

												</tbody>

											</table>

										</div>


										<!-- Order Total -->

										<div class="om-order-total">

											<span>Order Total</span>

											<strong>

												₹
												<fmt:formatNumber value="${order.totalAmount}" pattern="#,##0.00" />

											</strong>

										</div>


										<!-- Order Cancellation -->

										<div class="om-order-actions">

											<c:choose>

												<c:when test="${order.status eq 'PLACED'}">

													<form action="${pageContext.request.contextPath}/cancel-order"
														method="post"
														onsubmit="return confirm('Are you sure you want to cancel this order?');">

														<input type="hidden" name="orderId" value="${order.id}">

														<button type="submit" class="om-btn om-cancel-btn">

															Cancel Order

														</button>

													</form>

												</c:when>

												<c:when test="${order.status eq 'SHIPPED'}">

													<p class="om-muted">

														Shipped orders cannot be cancelled.

													</p>

												</c:when>

												<c:when test="${order.status eq 'DELIVERED'}">

													<p class="om-completed">

														✓ Order delivered successfully.

													</p>

												</c:when>

												<c:when test="${order.status eq 'CANCELLED'}">

													<p class="om-cancelled-message">

														This order has been cancelled.

													</p>

												</c:when>

											</c:choose>

										</div>

									</div>

								</article>

							</c:forEach>

						</div>

					</main>

					<footer class="footer">

						<p>

							&copy; 2026 AMZ Kart. All Rights Reserved.

						</p>

					</footer>

			</body>

			</html>