<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

			<!DOCTYPE html>
			<html>

			<head>

				<meta charset="UTF-8">

				<meta name="viewport" content="width=device-width, initial-scale=1.0">

				<title>Manage Orders | AMZ Kart</title>

				<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/order-management.css">

			</head>

			<body>

				<%@ include file="shop-nav.jspf" %>

					<main class="container">

						<%-- Page Heading --%>

							<div class="om-page-heading">

								<div>

									<h1 class="section-title">
										Manage Customer Orders
									</h1>

									<p class="section-description">
										Administrator Order Management Dashboard
									</p>

								</div>

								<a href="${pageContext.request.contextPath}/admin/products" class="btn">

									Manage Products

								</a>

							</div>


							<%-- Success Message --%>

								<c:if test="${not empty success}">

									<div class="success-message">

										<c:out value="${success}" />

									</div>

								</c:if>


								<%-- Error Message --%>

									<c:if test="${not empty error}">

										<div class="error-message">

											<c:out value="${error}" />

										</div>

									</c:if>


									<%-- Order Statistics --%>

										<div class="om-dashboard">

											<a class="om-stat-card"
												href="${pageContext.request.contextPath}/admin/orders">

												<span>Total Orders</span>

												<strong>${totalOrders}</strong>

											</a>


											<a class="om-stat-card om-stat-placed"
												href="${pageContext.request.contextPath}/admin/orders?status=PLACED">

												<span>Placed</span>

												<strong>${placedCount}</strong>

											</a>


											<a class="om-stat-card om-stat-shipped"
												href="${pageContext.request.contextPath}/admin/orders?status=SHIPPED">

												<span>Shipped</span>

												<strong>${shippedCount}</strong>

											</a>


											<a class="om-stat-card om-stat-delivered"
												href="${pageContext.request.contextPath}/admin/orders?status=DELIVERED">

												<span>Delivered</span>

												<strong>${deliveredCount}</strong>

											</a>


											<a class="om-stat-card om-stat-cancelled"
												href="${pageContext.request.contextPath}/admin/orders?status=CANCELLED">

												<span>Cancelled</span>

												<strong>${cancelledCount}</strong>

											</a>

										</div>


										<%-- Filter Orders --%>

											<form class="om-filter-form"
												action="${pageContext.request.contextPath}/admin/orders" method="get">

												<div>

													<label for="status">

														Filter by Status

													</label>

													<select name="status" id="status">

														<option value="ALL" ${selectedStatus eq 'ALL' ? 'selected' : ''
															}>

															All Orders

														</option>


														<option value="PLACED" ${selectedStatus eq 'PLACED' ? 'selected'
															: '' }>

															Placed

														</option>


														<option value="SHIPPED" ${selectedStatus eq 'SHIPPED'
															? 'selected' : '' }>

															Shipped

														</option>


														<option value="DELIVERED" ${selectedStatus eq 'DELIVERED'
															? 'selected' : '' }>

															Delivered

														</option>


														<option value="CANCELLED" ${selectedStatus eq 'CANCELLED'
															? 'selected' : '' }>

															Cancelled

														</option>

													</select>

												</div>


												<button type="submit" class="btn">

													Apply Filter

												</button>


												<a href="${pageContext.request.contextPath}/admin/orders"
													class="btn btn-secondary">

													Reset

												</a>

											</form>


											<p class="om-result-count">

												${filteredCount} orders found

											</p>


											<%-- Empty Orders --%>

												<c:if test="${empty orders}">

													<div class="empty-message">

														<h2>No Orders Found</h2>

														<p>

															No customer orders match the selected status.

														</p>

														<a href="${pageContext.request.contextPath}/admin/orders"
															class="btn">

															View All Orders

														</a>

													</div>

												</c:if>


												<%-- Customer Orders --%>

													<div class="om-order-list">

														<c:forEach var="order" items="${orders}">

															<article class="om-order-card">


																<%-- Order Header --%>

																	<div class="om-order-header">

																		<div>

																			<span>Order ID</span>

																			<h3>#${order.id}</h3>

																		</div>


																		<div>

																			<span>Customer ID</span>

																			<strong>${order.customerId}</strong>

																		</div>


																		<div>

																			<span>Order Date</span>

																			<strong>

																				<c:out value="${order.orderDate}" />

																			</strong>

																		</div>


																		<div>

																			<span>Order Total</span>

																			<strong>

																				₹
																				<fmt:formatNumber
																					value="${order.totalAmount}"
																					pattern="#,##0.00" />

																			</strong>

																		</div>


																		<div>

																			<span
																				class="om-status om-status-<c:out value='${order.status}'/>">

																				<c:out value="${order.status}" />

																			</span>

																		</div>

																	</div>


																	<%-- Order Body --%>

																		<div class="om-order-body">


																			<%-- Order Information --%>

																				<div class="om-order-info">


																					<%-- Delivery Address --%>

																						<div>

																							<h4>Delivery Address</h4>

																							<p class="om-address">

																								<c:out
																									value="${order.address}" />

																							</p>

																						</div>


																						<%-- Payment Information --%>

																							<div>

																								<h4>Payment Method</h4>

																								<p>

																									<c:out
																										value="${order.paymentMethod}" />

																								</p>

																								<c:choose>

																									<c:when
																										test="${order.status eq 'CANCELLED'}">

																										<p
																											class="om-muted">

																											No payment
																											required.

																										</p>

																									</c:when>


																									<c:when
																										test="${order.status eq 'DELIVERED'}">

																										<p
																											class="om-muted">

																											Delivery
																											recorded.
																											Cash
																											collection
																											is not
																											tracked
																											separately.

																										</p>

																									</c:when>


																									<c:otherwise>

																										<p
																											class="om-muted">

																											Cash
																											collection
																											due at
																											delivery.

																										</p>

																									</c:otherwise>

																								</c:choose>

																							</div>

																				</div>


																				<%-- Ordered Products --%>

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

																								<c:forEach var="item"
																									items="${order.items}">

																									<tr>

																										<td>

																											<c:out
																												value="${item.productName}" />

																										</td>


																										<td>

																											₹
																											<fmt:formatNumber
																												value="${item.price}"
																												pattern="#,##0.00" />

																										</td>


																										<td>

																											${item.quantity}

																										</td>


																										<td>

																											₹
																											<fmt:formatNumber
																												value="${item.subtotal}"
																												pattern="#,##0.00" />

																										</td>

																									</tr>

																								</c:forEach>

																							</tbody>

																						</table>

																					</div>


																					<%-- Order Total --%>

																						<div class="om-order-total">

																							<span>Order Total</span>

																							<strong>

																								₹
																								<fmt:formatNumber
																									value="${order.totalAmount}"
																									pattern="#,##0.00" />

																							</strong>

																						</div>


																						<%-- Administrator Order Actions
																							--%>

																							<div
																								class="om-order-actions">

																								<c:choose>

																									<%-- PLACED To
																										SHIPPED --%>

																										<c:when
																											test="${order.status eq 'PLACED'}">

																											<form
																												action="${pageContext.request.contextPath}/admin/update-order-status"
																												method="post"
																												onsubmit="return confirm('Mark this order as shipped?');">

																												<input
																													type="hidden"
																													name="orderId"
																													value="${order.id}">


																												<input
																													type="hidden"
																													name="newStatus"
																													value="SHIPPED">


																												<button
																													type="submit"
																													class="om-btn om-ship-btn">

																													Mark
																													as
																													Shipped

																												</button>

																											</form>

																										</c:when>


																										<%-- SHIPPED To
																											DELIVERED
																											--%>

																											<c:when
																												test="${order.status eq 'SHIPPED'}">

																												<form
																													action="${pageContext.request.contextPath}/admin/update-order-status"
																													method="post"
																													onsubmit="return confirm('Confirm that this order has been delivered?');">

																													<input
																														type="hidden"
																														name="orderId"
																														value="${order.id}">


																													<input
																														type="hidden"
																														name="newStatus"
																														value="DELIVERED">


																													<button
																														type="submit"
																														class="om-btn om-deliver-btn">

																														Mark
																														as
																														Delivered

																													</button>

																												</form>

																											</c:when>


																											<%-- DELIVERED
																												Order
																												--%>

																												<c:when
																													test="${order.status eq 'DELIVERED'}">

																													<p
																														class="om-completed">

																														✓
																														Order
																														delivered
																														successfully.
																														No
																														further
																														status
																														changes
																														allowed.

																													</p>

																												</c:when>


																												<%-- CANCELLED
																													Order
																													--%>

																													<c:when
																														test="${order.status eq 'CANCELLED'}">

																														<p
																															class="om-cancelled-message">

																															Order
																															cancelled.
																															No
																															further
																															status
																															changes
																															allowed.

																														</p>

																													</c:when>


																													<%-- Unknown
																														Order
																														Status
																														--%>

																														<c:otherwise>

																															<p
																																class="om-muted">

																																No
																																status
																																update
																																available.

																															</p>

																														</c:otherwise>

																								</c:choose>

																							</div>

																		</div>

															</article>

														</c:forEach>

													</div>

					</main>


					<%-- Footer --%>

						<footer class="footer">

							<p>

								&copy; 2026 AMZ Kart. All Rights Reserved.

							</p>

						</footer>

			</body>

			</html>