<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>

		<!DOCTYPE html>
		<html>

		<head>

			<meta charset="UTF-8">

			<meta name="viewport" content="width=device-width, initial-scale=1.0">

			<title>Error | AMZ Kart</title>

			<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

			<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

		</head>

		<body>

			<header class="navbar">

				<a class="logo" href="${pageContext.request.contextPath}/">

					<img class="logo-img" src="${pageContext.request.contextPath}/images/logo.png" alt="AMZ Kart">

				</a>

			</header>


			<main class="container">

				<div class="empty-message">

					<h1>

						Error ${statusCode}

					</h1>

					<h2>

						<c:out value="${errorTitle}" />

					</h2>

					<div class="error-message">

						<c:out value="${errorMessage}" />

					</div>

					<p>

						We could not complete your request.
						Please check your details and try again.

					</p>

					<br>

					<a href="${pageContext.request.contextPath}/products" class="btn">

						Browse Products

					</a>

					<a href="${pageContext.request.contextPath}/" class="btn btn-secondary">

						Go To Home

					</a>

				</div>

			</main>


			<footer class="footer">

				<p>

					&copy; 2026 AMZ Kart. All Rights Reserved.

				</p>

			</footer>

		</body>

		</html>