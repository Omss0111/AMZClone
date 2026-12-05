<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>

	<%@ taglib prefix="c" uri="jakarta.tags.core" %>

		<!DOCTYPE html>
		<html>

		<head>

			<meta charset="UTF-8">

			<meta name="viewport" content="width=device-width, initial-scale=1.0">

			<title>My Profile | AMZ Kart</title>

			<link rel="icon" href="${pageContext.request.contextPath}/images/logo.png">

			<link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">

		</head>

		<body>

			<!-- Navigation Bar -->

			<%@ include file="shop-nav.jspf" %>


				<main class="container">

					<h1 class="section-title">
						My Profile
					</h1>

					<p class="section-description">

						Manage your personal information and account security.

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


					<div class="account-profile">


						<!-- ===================================
                 VIEW PROFILE SECTION
                 =================================== -->

						<div id="viewProfile" class="account-panel">

							<div class="account-profile-header">

								<div class="account-avatar">

									👤

								</div>

								<div>

									<h2>

										<c:out value="${sessionScope.loggedUser.name}" />

									</h2>

									<p>AMZ Kart Member</p>

								</div>

							</div>


							<!-- Customer ID -->

							<div class="account-profile-row">

								<span>Customer ID</span>

								<strong>

									${sessionScope.loggedUser.id}

								</strong>

							</div>


							<!-- Full Name -->

							<div class="account-profile-row">

								<span>Full Name</span>

								<strong>

									<c:out value="${sessionScope.loggedUser.name}" />

								</strong>

							</div>


							<!-- Email -->

							<div class="account-profile-row">

								<span>Email Address</span>

								<strong>

									<c:out value="${sessionScope.loggedUser.email}" />

								</strong>

							</div>


							<!-- Mobile Number -->

							<div class="account-profile-row">

								<span>Mobile Number</span>

								<strong>

									<c:out value="${sessionScope.loggedUser.mobile}" />

								</strong>

							</div>


							<!-- Username -->

							<div class="account-profile-row">

								<span>Username</span>

								<strong>

									<c:out value="${sessionScope.loggedUser.username}" />

								</strong>

							</div>


							<!-- Profile Actions -->

							<div class="account-action-buttons">

								<button type="button" class="btn" onclick="showProfileSection('editProfile')">

									Edit Profile

								</button>


								<button type="button" class="btn btn-orange"
									onclick="showProfileSection('changePassword')">

									Change Password

								</button>

							</div>

						</div>


						<!-- ===================================
                 EDIT PROFILE SECTION
                 =================================== -->

						<div id="editProfile" class="account-panel" hidden>

							<h2>Edit Profile</h2>

							<p class="account-subtitle">

								Update your personal information.

							</p>


							<form action="${pageContext.request.contextPath}/update-profile" method="post"
								id="editProfileForm">


								<!-- Full Name -->

								<div class="form-group">

									<label for="name">

										Full Name

									</label>

									<input type="text" id="name" name="name" maxlength="255"
										value="<c:out value='${sessionScope.loggedUser.name}'/>" required>

								</div>


								<!-- Email -->

								<div class="form-group">

									<label for="email">

										Email Address

									</label>

									<input type="email" id="email" name="email" maxlength="255"
										value="<c:out value='${sessionScope.loggedUser.email}'/>" required>

								</div>


								<!-- Mobile Number -->

								<div class="form-group">

									<label for="mobile">

										Mobile Number

									</label>

									<input type="tel" id="mobile" name="mobile" maxlength="10" pattern="[0-9]{10}"
										inputmode="numeric" title="Enter a valid 10-digit mobile number"
										value="<c:out value='${sessionScope.loggedUser.mobile}'/>" required>

								</div>


								<!-- Username -->

								<div class="form-group">

									<label for="username">

										Username

									</label>

									<input type="text" id="username" name="username" maxlength="255"
										value="<c:out value='${sessionScope.loggedUser.username}'/>" required>

								</div>


								<!-- Buttons -->

								<div class="account-action-buttons">

									<button type="submit" class="btn">

										Save Changes

									</button>

									<button type="button" class="btn btn-secondary"
										onclick="showProfileSection('viewProfile')">

										Cancel

									</button>

								</div>

							</form>

						</div>


						<!-- ===================================
                 CHANGE PASSWORD SECTION
                 =================================== -->

						<div id="changePassword" class="account-panel" hidden>

							<h2>Change Password</h2>

							<p class="account-subtitle">

								Update your password to keep your account secure.

							</p>


							<form action="${pageContext.request.contextPath}/change-password" method="post"
								id="changePasswordForm">


								<!-- Current Password -->

								<div class="form-group">

									<label for="oldPassword">

										Current Password

									</label>

									<div class="account-password-input">

										<input type="password" id="oldPassword" name="oldPassword"
											placeholder="Enter current password" autocomplete="current-password"
											required>

										<button type="button" class="password-toggle"
											onclick="togglePassword('oldPassword', this)"
											aria-label="Show current password">

											Show

										</button>

									</div>

								</div>


								<!-- New Password -->

								<div class="form-group">

									<label for="newPassword">

										New Password

									</label>

									<div class="account-password-input">

										<input type="password" id="newPassword" name="newPassword"
											placeholder="Enter new password" autocomplete="new-password" minlength="8"
											maxlength="72" required>

										<button type="button" class="password-toggle"
											onclick="togglePassword('newPassword', this)"
											aria-label="Show new password">

											Show

										</button>

									</div>

								</div>


								<!-- Confirm New Password -->

								<div class="form-group">

									<label for="confirmPassword">

										Confirm New Password

									</label>

									<div class="account-password-input">

										<input type="password" id="confirmPassword" name="confirmPassword"
											placeholder="Confirm new password" autocomplete="new-password" minlength="8"
											maxlength="72" required>

										<button type="button" class="password-toggle"
											onclick="togglePassword('confirmPassword', this)"
											aria-label="Show confirmation password">

											Show

										</button>

									</div>

								</div>


								<!-- Password Requirements -->

								<div class="password-requirements">

									<h4>Password Requirements</h4>

									<ul>

										<li>
											At least 8 characters.
										</li>

										<li>
											Different from your current password.
										</li>

										<li>
											New password and confirmation must match.
										</li>

									</ul>

								</div>


								<p class="password-security-note">

									You will be logged out after successfully
									changing your password.

								</p>


								<!-- Buttons -->

								<div class="account-action-buttons">

									<button type="submit" class="btn">

										Update Password

									</button>

									<button type="button" class="btn btn-secondary"
										onclick="showProfileSection('viewProfile')">

										Cancel

									</button>

								</div>

							</form>

						</div>


						<!-- ===================================
                 QUICK LINKS
                 =================================== -->

						<div class="account-panel">

							<h2>Quick Links</h2>

							<div class="account-quick-links">

								<a href="${pageContext.request.contextPath}/products">

									🛍️ Browse Products

								</a>

								<a href="${pageContext.request.contextPath}/cart">

									🛒 My Cart

								</a>

								<a href="${pageContext.request.contextPath}/orders">

									📦 My Orders

								</a>

							</div>

						</div>


						<!-- Logout -->

						<div class="account-panel account-logout-panel">

							<h2>Account Session</h2>

							<p>

								Sign out of your AMZ Kart account.

							</p>

							<form action="${pageContext.request.contextPath}/logout" method="post">

								<button type="submit" class="account-logout-btn">

									Logout

								</button>

							</form>

						</div>

					</div>

				</main>


				<!-- Footer -->

				<footer class="footer">

					<p>

						&copy; 2026 AMZ Kart. All Rights Reserved.

					</p>

				</footer>


				<!-- JavaScript -->

				<script>

					// Show Selected Profile Section

					function showProfileSection(sectionId) {

						document.getElementById("viewProfile").hidden = true;

						document.getElementById("editProfile").hidden = true;

						document.getElementById("changePassword").hidden = true;


						document.getElementById(sectionId).hidden = false;

						// Clear Password Fields When Leaving The Form

						if (sectionId !== "changePassword") {

							document.getElementById("changePasswordForm").reset();
						}

					}


					// Show Or Hide Password

					function togglePassword(inputId, button) {

						const input =
							document.getElementById(inputId);

						if (input.type === "password") {

							input.type = "text";

							button.textContent = "Hide";

							button.setAttribute(
								"aria-label", "Hide password");

						} else {

							input.type = "password";

							button.textContent = "Show";

							button.setAttribute(
								"aria-label", "Show password");
						}
					}

				</script>


				<!-- Reopen Edit Profile If Validation Fails -->

				<c:if test="${profileSection eq 'edit'}">

					<script>

						showProfileSection("editProfile");

					</script>

				</c:if>


				<!-- Reopen Change Password If Validation Fails -->

				<c:if test="${profileSection eq 'password'}">

					<script>

						showProfileSection("changePassword");

					</script>

				</c:if>

		</body>

		</html>