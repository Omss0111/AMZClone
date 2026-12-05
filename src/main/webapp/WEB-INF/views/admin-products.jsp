<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

			<!DOCTYPE html>
			<html>

			<head>

				<meta charset="UTF-8">

				<meta name="viewport" content="width=device-width, initial-scale=1.0">

				<title>
					${adminMode ? 'Manage Products' : 'Sell Products'} | AMZ Kart
				</title>

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

				<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

			</head>

			<body>

				<%@ include file="shop-nav.jspf" %>

					<main class="container">

						<!-- Page Heading -->

						<c:choose>

							<c:when test="${adminMode}">

								<h1 class="section-title">
									Admin - Product Management
								</h1>

								<p class="section-description">
									Manage all products available on AMZ Kart.
								</p>

							</c:when>

							<c:otherwise>

								<h1 class="section-title">
									Sell Products
								</h1>

								<p class="section-description">
									Add and manage your own products on AMZ Kart.
								</p>

							</c:otherwise>

						</c:choose>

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

						<!-- Add or Edit Product -->

						<div class="profile-card">

							<h2>
								${empty editing ? 'Add New Product' : 'Update Product'}
							</h2>

							<br>

							<form action="${pageContext.request.contextPath}${savePath}" method="post">

								<c:if test="${not empty editing}">

									<input type="hidden" name="id" value="${editing.id}">

								</c:if>

								<!-- Product Name -->

								<div class="form-group">

									<label>Product Name</label>

									<input type="text" name="name" value="<c:out value='${editing.name}'/>"
										placeholder="Enter product name" maxlength="255" required>

								</div>

								<!-- Category -->

								<div class="form-group">

									<label>Category</label>

									<select name="category" required>

										<c:forEach var="cat" items="${categories}">

											<c:choose>

												<c:when test="${editing.category == cat}">

													<option value="${cat}" selected>
														${cat}
													</option>

												</c:when>

												<c:otherwise>

													<option value="${cat}">
														${cat}
													</option>

												</c:otherwise>

											</c:choose>

										</c:forEach>

									</select>

								</div>

								<!-- Description -->

								<div class="form-group">

									<label>Description</label>

									<input type="text" name="description"
										value="<c:out value='${editing.description}'/>"
										placeholder="Enter product description" maxlength="255" required>

								</div>

								<!-- Price -->

								<div class="form-group">

									<label>Price (₹)</label>

									<input type="number" name="price" value="${editing.price}"
										placeholder="Enter product price" min="0.01" step="0.01" required>

								</div>

								<!-- Quantity -->

								<div class="form-group">

									<label>Available Quantity</label>

									<input type="number" name="quantity" value="${editing.quantity}"
										placeholder="Enter available stock" min="0" required>

								</div>

								<!-- Product Image URL -->

								<div class="form-group">

									<label>Product Image URL</label>

									<input type="url" name="imageUrl" id="imageUrl"
										value="<c:out value='${editing.imageUrl}'/>"
										placeholder="https://example.com/product.jpg" maxlength="2048"
										onchange="previewImage()">

									<c:if test="${not empty editing}">

										<p>Leave unchanged to keep the existing image.</p>

									</c:if>

								</div>

								<!-- Image Preview -->

								<div class="form-group">

									<label>Image Preview</label>

									<div class="product-image">

										<c:choose>

											<c:when test="${not empty editing.imageUrl}">

												<img id="imagePreview" src="<c:out value='${editing.imageUrl}'/>"
													alt="Product Preview" referrerpolicy="no-referrer">

											</c:when>

											<c:when test="${not empty editing.imageType}">

												<img id="imagePreview"
													src="${pageContext.request.contextPath}/product-image/${editing.id}"
													alt="Product Preview">

											</c:when>

											<c:otherwise>

												<img id="imagePreview" alt="Product Preview" style="display:none;"
													referrerpolicy="no-referrer">

											</c:otherwise>

										</c:choose>

									</div>

									<p id="previewMessage"></p>

								</div>

								<!-- Submit Button -->

								<button type="submit" class="btn btn-full">

									${empty editing ? 'Add Product' : 'Update Product'}

								</button>

								<c:if test="${not empty editing}">

									<br><br>

									<a href="${pageContext.request.contextPath}${managePath}"
										class="btn btn-orange btn-full">

										Cancel Editing

									</a>

								</c:if>

							</form>

						</div>

						<br><br>

						<!-- Product List -->

						<h2 class="section-title">

							${adminMode ? 'All Products' : 'My Selling Products'}

						</h2>

						<c:if test="${empty products}">

							<div class="empty-message">

								<h2>No Products Found</h2>

								<p>You have not added any products here yet.</p>

							</div>

						</c:if>

						<div class="product-grid">

							<c:forEach var="product" items="${products}">

								<div class="product-card">

									<!-- Product Image -->

									<div class="product-image">

										<c:choose>

											<c:when test="${not empty product.imageUrl}">

												<img src="<c:out value='${product.imageUrl}'/>"
													alt="<c:out value='${product.name}'/>" referrerpolicy="no-referrer"
													loading="lazy">

											</c:when>

											<c:when test="${not empty product.imageType}">

												<img src="${pageContext.request.contextPath}/product-image/${product.id}"
													alt="<c:out value='${product.name}'/>">

											</c:when>

											<c:otherwise>

												📦

											</c:otherwise>

										</c:choose>

									</div>

									<!-- Product Category -->

									<p class="product-category">

										<c:out value="${product.category}" />

									</p>

									<!-- Product Name -->

									<h3>

										<c:out value="${product.name}" />

									</h3>

									<!-- Description -->

									<p class="product-description">

										<c:out value="${product.description}" />

									</p>

									<!-- Price -->

									<p class="price">

										₹
										<fmt:formatNumber value="${product.price}" minFractionDigits="2"
											maxFractionDigits="2" />

									</p>

									<!-- Stock -->

									<p class="stock">

										Available Stock: ${product.quantity}

									</p>

									<!-- Seller Information: Admin Only -->

									<c:if test="${adminMode}">

										<p>

											<strong>Owner:</strong>

											<c:choose>

												<c:when test="${not empty product.ownerId}">

													Customer #${product.ownerId}

												</c:when>

												<c:otherwise>

													AMZ Kart Store

												</c:otherwise>

											</c:choose>

										</p>

									</c:if>

									<!-- Edit Product Button -->

									<div class="product-actions">

										<a href="${pageContext.request.contextPath}${managePath}?id=${product.id}"
											class="btn btn-full">

											Edit Product

										</a>

									</div>

								</div>

							</c:forEach>

						</div>

					</main>

					<footer class="footer">

						<h2>AMZ Kart</h2>

						<p>

							${adminMode ? 'Product Administration' : 'Seller Dashboard'}

						</p>

						<p>&copy; 2026 AMZ Kart. All Rights Reserved.</p>

					</footer>

					<script>

						function previewImage() {

							let url = document.getElementById("imageUrl").value.trim();

							let image = document.getElementById("imagePreview");

							let message = document.getElementById("previewMessage");

							if (url.startsWith("https://")) {

								image.onload = function () {

									message.innerText = "";
								};

								image.onerror = function () {

									image.style.display = "none";

									message.innerText =
										"Unable to load image. Check the URL.";
								};

								image.style.display = "block";

								image.src = url;

							} else {

								image.style.display = "none";

								message.innerText = url === ""
									? ""
									: "Enter a valid HTTPS image URL.";
							}
						}

					</script>

			</body>

			</html>