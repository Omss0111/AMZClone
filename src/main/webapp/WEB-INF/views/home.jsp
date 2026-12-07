<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>

		<!DOCTYPE html>
		<html lang="en">

		<head>

			<meta charset="UTF-8">

			<meta name="viewport" content="width=device-width, initial-scale=1.0">

			<title>AMZ Kart - Home</title>

			<link rel="icon" type="image/png" href="${pageContext.request.contextPath}/images/logo.png">

			<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

		</head>

		<body>

			<!-- ================= NAVBAR ================= -->

			<header class="navbar">

				<!-- Logo -->

				<a href="${pageContext.request.contextPath}/home" class="logo">

					<img src="${pageContext.request.contextPath}/images/logo.png" alt="AMZKart" class="logo-img">

				</a>


				<!-- Search Bar -->

				<form action="${pageContext.request.contextPath}/products" method="get" class="search-bar">

					<input type="text" name="keyword" placeholder="Search AMZ Kart">

					<button type="submit">Search</button>

				</form>


				<!-- Navigation Links -->

				<nav class="nav-links">

					<a href="${pageContext.request.contextPath}/home">
						Home
					</a>

					<a href="${pageContext.request.contextPath}/products">
						Products
					</a>

					<a href="${pageContext.request.contextPath}/cart">
						Cart
					</a>

					<a href="${pageContext.request.contextPath}/orders">
						My Orders
					</a>

					<a href="${pageContext.request.contextPath}/profile">
						My Profile
					</a>


					<!-- Administrator / Seller Navigation -->

					<c:choose>

						<c:when test="${isAdmin}">

							<a href="${pageContext.request.contextPath}/admin/products">
								Manage Products
							</a>

							<a href="${pageContext.request.contextPath}/admin/orders">
								Manage Orders
							</a>

						</c:when>

						<c:otherwise>

							<a href="${pageContext.request.contextPath}/seller/products">
								Sell Products
							</a>

						</c:otherwise>

					</c:choose>


					<!-- Logout -->

					<form action="${pageContext.request.contextPath}/logout" method="post">

						<button type="submit" class="btn btn-orange">
							Logout
						</button>

					</form>

				</nav>

			</header>


			<!-- ================= SECOND NAVBAR ================= -->

			<nav class="sub-navbar">

				<a href="${pageContext.request.contextPath}/products?category=Electronics">
					Electronics
				</a>

				<a href="${pageContext.request.contextPath}/products?category=Fashion">
					Fashion
				</a>

				<a href="${pageContext.request.contextPath}/products?category=Home">
					Home &amp; Kitchen
				</a>

				<a href="${pageContext.request.contextPath}/products?category=Accessories">
					Accessories
				</a>

			</nav>


			<!-- ================= MAIN CONTAINER ================= -->

			<main class="container">


				<!-- Success Message -->

				<c:if test="${not empty msg}">

					<div class="success-message">

						<c:out value="${msg}" />

					</div>

				</c:if>


				<!-- Additional Success Message -->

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


				<!-- ================= WELCOME BANNER ================= -->

				<section class="welcome-banner">

					<h1>
						Welcome,
						<c:out value="${sessionScope.loggedUser.name}" />!
					</h1>

					<p>
						Discover amazing products, exciting offers
						and everything you need in one place.
					</p>

					<div class="hero-buttons">

						<a href="${pageContext.request.contextPath}/products" class="btn">

							Shop Now

						</a>

						<a href="${pageContext.request.contextPath}/orders" class="btn-secondary">

							My Orders

						</a>

						<a href="${pageContext.request.contextPath}/profile" class="btn-secondary">

							My Profile

						</a>

					</div>

				</section>


				<!-- ================= SHOP BY CATEGORY ================= -->

				<h2 class="section-title">

					Shop by Category

				</h2>

				<div class="category-grid">


					<!-- Electronics -->

					<div class="category-card">

						<div class="category-icon">📱</div>

						<h3>Electronics</h3>

						<p>Mobiles, laptops and gadgets</p>

						<a href="${pageContext.request.contextPath}/products?category=Electronics">
							Explore Products
						</a>

					</div>


					<!-- Fashion -->

					<div class="category-card">

						<div class="category-icon">👕</div>

						<h3>Fashion</h3>

						<p>Trendy clothes and footwear</p>

						<a href="${pageContext.request.contextPath}/products?category=Fashion">
							Explore Products
						</a>

					</div>


					<!-- Home and Kitchen -->

					<div class="category-card">

						<div class="category-icon">🏠</div>

						<h3>Home &amp; Kitchen</h3>

						<p>Everything for your home</p>

						<a href="${pageContext.request.contextPath}/products?category=Home">
							Explore Products
						</a>

					</div>


					<!-- Accessories -->

					<div class="category-card">

						<div class="category-icon">🎧</div>

						<h3>Accessories</h3>

						<p>Headphones and accessories</p>

						<a href="${pageContext.request.contextPath}/products?category=Accessories">
							Explore Products
						</a>

					</div>

				</div>

			</main>


			<!-- ================= FEATURES ================= -->

			<section class="features">

				<div class="feature">

					<div class="feature-icon">🚚</div>

					<h3>Fast Delivery</h3>

					<p>Convenient doorstep delivery</p>

				</div>

				<div class="feature">

					<div class="feature-icon">🔒</div>

					<h3>Secure Shopping</h3>

					<p>Shop with confidence</p>

				</div>

				<div class="feature">

					<div class="feature-icon">📦</div>

					<h3>Wide Selection</h3>

					<p>Explore different categories</p>

				</div>

				<div class="feature">

					<div class="feature-icon">💬</div>

					<h3>Customer Support</h3>

					<p>Here to help you</p>

				</div>

			</section>


			<!-- ================= FOOTER ================= -->

			<footer class="footer">

				<h2>AMZ Kart</h2>

				<p>Your Online Shopping Destination</p>

				<p>&copy; 2026 AMZ Kart. All Rights Reserved.</p>

			</footer>

		</body>

		</html>