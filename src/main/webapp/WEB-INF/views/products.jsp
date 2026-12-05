<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>
		<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

			<!DOCTYPE html>
			<html>

			<head>

				<meta charset="UTF-8">

				<meta name="viewport" content="width=device-width, initial-scale=1.0">

				<title>Products | AMZ Kart</title>

				<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

				<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

			</head>

			<body>

				<!-- Navigation Bar -->

				<%@ include file="shop-nav.jspf" %>


					<!-- Category Navigation -->

					<div class="sub-navbar">

						<c:url var="allUrl" value="/products">
							<c:param name="keyword" value="${keyword}" />
							<c:param name="sort" value="${sort}" />
						</c:url>

						<c:url var="electronicsUrl" value="/products">
							<c:param name="category" value="Electronics" />
							<c:param name="keyword" value="${keyword}" />
							<c:param name="sort" value="${sort}" />
						</c:url>

						<c:url var="fashionUrl" value="/products">
							<c:param name="category" value="Fashion" />
							<c:param name="keyword" value="${keyword}" />
							<c:param name="sort" value="${sort}" />
						</c:url>

						<c:url var="homeUrl" value="/products">
							<c:param name="category" value="Home" />
							<c:param name="keyword" value="${keyword}" />
							<c:param name="sort" value="${sort}" />
						</c:url>

						<c:url var="accessoriesUrl" value="/products">
							<c:param name="category" value="Accessories" />
							<c:param name="keyword" value="${keyword}" />
							<c:param name="sort" value="${sort}" />
						</c:url>

						<a href="<c:out value='${allUrl}'/>">
							All Products
						</a>

						<a href="<c:out value='${electronicsUrl}'/>">
							Electronics
						</a>

						<a href="<c:out value='${fashionUrl}'/>">
							Fashion
						</a>

						<a href="<c:out value='${homeUrl}'/>">
							Home &amp; Kitchen
						</a>

						<a href="<c:out value='${accessoriesUrl}'/>">
							Accessories
						</a>

					</div>


					<main class="container">

						<h1 class="section-title">
							Explore Our Products
						</h1>

						<p class="section-description">
							Find the best products at amazing prices.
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


						<!-- Search, Filter And Sorting -->

						<form class="product-filter-form" action="${pageContext.request.contextPath}/products"
							method="get">


							<!-- Product Search -->

							<div class="filter-group">

								<label for="keyword">
									Search Products
								</label>

								<input type="text" id="keyword" name="keyword" placeholder="Enter product name..."
									value="<c:out value='${keyword}'/>">

							</div>


							<!-- Category Filter -->

							<div class="filter-group">

								<label for="category">
									Category
								</label>

								<select name="category" id="category">

									<option value="" ${empty category ? 'selected' : '' }>

										All Categories

									</option>

									<option value="Electronics" ${category eq 'Electronics' ? 'selected' : '' }>

										Electronics

									</option>

									<option value="Fashion" ${category eq 'Fashion' ? 'selected' : '' }>

										Fashion

									</option>

									<option value="Home" ${category eq 'Home' ? 'selected' : '' }>

										Home &amp; Kitchen

									</option>

									<option value="Accessories" ${category eq 'Accessories' ? 'selected' : '' }>

										Accessories

									</option>

								</select>

							</div>


							<!-- Price Sorting -->

							<div class="filter-group">

								<label for="sort">
									Sort By
								</label>

								<select name="sort" id="sort">

									<option value="" ${empty sort ? 'selected' : '' }>

										Default

									</option>

									<option value="lowToHigh" ${sort eq 'lowToHigh' ? 'selected' : '' }>

										Price: Low to High

									</option>

									<option value="highToLow" ${sort eq 'highToLow' ? 'selected' : '' }>

										Price: High to Low

									</option>

								</select>

							</div>


							<!-- Apply Filters -->

							<div class="filter-buttons">

								<button type="submit" class="btn">

									Apply Filters

								</button>

								<a href="${pageContext.request.contextPath}/products" class="btn btn-secondary">

									Reset

								</a>

							</div>

						</form>


						<!-- Total Products Found -->

						<div class="product-result-bar">

							<p>

								<strong>${productCount}</strong>
								products found

							</p>

							<c:if test="${not empty keyword}">

								<p>
									Search:
									<strong>
										<c:out value="${keyword}" />
									</strong>
								</p>

							</c:if>

						</div>


						<!-- No Products Found -->

						<c:if test="${empty products}">

							<div class="empty-message">

								<h2>No Products Found</h2>

								<p>
									No products match your search or filters.
								</p>

								<a href="${pageContext.request.contextPath}/products" class="btn">

									View All Products

								</a>

							</div>

						</c:if>


						<!-- Product Cards -->

						<div class="product-grid">

							<c:forEach var="product" items="${products}">

								<div class="product-card">


									<!-- Product Image -->

									<div class="product-image">

										<c:choose>

											<c:when test="${not empty product.imageUrl}">

												<img src="<c:out value='${product.imageUrl}'/>"
													alt="<c:out value='${product.name}'/>" loading="lazy"
													referrerpolicy="no-referrer">

											</c:when>

											<c:when test="${not empty product.imageType}">

												<img src="${pageContext.request.contextPath}/product-image/${product.id}"
													alt="<c:out value='${product.name}'/>">

											</c:when>

											<c:otherwise>

												<span>📦</span>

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


									<!-- Product Description -->

									<p class="product-description">

										<c:out value="${product.description}" />

									</p>


									<!-- Product Price -->

									<p class="price">

										₹
										<fmt:formatNumber value="${product.price}" pattern="#,##0.00" />

									</p>


									<!-- Stock And Shopping Actions -->

									<c:choose>

										<c:when test="${product.quantity > 0}">

											<p class="stock">

												In Stock: ${product.quantity}

											</p>

											<div class="product-actions">


												<!-- Add To Cart -->

												<form action="${pageContext.request.contextPath}/add-to-cart"
													method="post">

													<input type="hidden" name="productId" value="${product.id}">

													<button type="submit" class="btn btn-full">

														Add to Cart

													</button>

												</form>


												<!-- Buy Now -->

												<form action="${pageContext.request.contextPath}/buy-now" method="post">

													<input type="hidden" name="productId" value="${product.id}">

													<button type="submit" class="btn btn-orange btn-full">

														Buy Now

													</button>

												</form>

											</div>

										</c:when>

										<c:otherwise>

											<p class="out-of-stock">

												Out of Stock

											</p>

											<button type="button" class="btn btn-full" disabled>

												Currently Unavailable

											</button>

										</c:otherwise>

									</c:choose>

								</div>

							</c:forEach>

						</div>

					</main>


					<!-- Footer -->

					<footer class="footer">

						<p>

							&copy; 2026 AMZ Kart.
							All Rights Reserved.

						</p>

					</footer>

			</body>

			</html>