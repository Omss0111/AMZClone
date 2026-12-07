<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>

		<!DOCTYPE html>
		<html lang="en">

		<head>

			<meta charset="UTF-8">

			<meta name="viewport" content="width=device-width, initial-scale=1.0">

			<title>AMZ Kart - Your Online Shopping Destination</title>

			<link rel="icon" type="image/png" href="${pageContext.request.contextPath}/images/logo.png">

			<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

		</head>

		<body>


			<!-- ================= NAVBAR ================= -->

			<header class="navbar">


				<!-- Logo -->

				<a href="${pageContext.request.contextPath}/" class="logo">

					<img src="${pageContext.request.contextPath}/images/logo.png" alt="AMZKart" class="logo-img">

				</a>


				<!-- Navigation Links -->

				<nav class="nav-links">

					<a href="${pageContext.request.contextPath}/">
						Home
					</a>

					<a href="${pageContext.request.contextPath}/products">
						Products
					</a>

					<c:choose>

						<c:when test="${empty sessionScope.loggedUser}">

							<a href="${pageContext.request.contextPath}/login-page">
								Login
							</a>

							<a href="${pageContext.request.contextPath}/register-page">
								Register
							</a>

						</c:when>

						<c:otherwise>

							<a href="${pageContext.request.contextPath}/home">
								My Account
							</a>

							<a href="${pageContext.request.contextPath}/cart">
								Cart
							</a>

						</c:otherwise>

					</c:choose>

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


			<!-- ================= HERO SECTION ================= -->

			<section class="hero">

				<h1>
					Welcome to AMZ<span>Kart</span>
				</h1>

				<p>

					Discover amazing products at amazing prices.

					<br>

					Your favourite online shopping destination.

				</p>

				<div class="hero-buttons">

					<a href="${pageContext.request.contextPath}/products" class="btn">

						Shop Now

					</a>

					<c:choose>

						<c:when test="${empty sessionScope.loggedUser}">

							<a href="${pageContext.request.contextPath}/register-page" class="btn-secondary">

								Create Account

							</a>

						</c:when>

						<c:otherwise>

							<a href="${pageContext.request.contextPath}/home" class="btn-secondary">

								My Account

							</a>

						</c:otherwise>

					</c:choose>

				</div>

			</section>


			<!-- ================= SHOP BY CATEGORY ================= -->

			<main class="container">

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