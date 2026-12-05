package com.tka.security;

import java.io.IOException;
import java.net.URI;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RequestSecurityFilter extends OncePerRequestFilter {

	private static final Logger logger = LoggerFactory.getLogger(RequestSecurityFilter.class);

	private final URI allowedOrigin;

	// 1. Configure Trusted Website Origin

	public RequestSecurityFilter(

			@Value("${amz.security.allowed-origin:http://localhost:8080}") String origin) {

		allowedOrigin = URI.create(origin);

		if (!isValidHttpUri(allowedOrigin) || hasPath(allowedOrigin) || allowedOrigin.getQuery() != null
				|| allowedOrigin.getFragment() != null) {

			throw new IllegalArgumentException("Invalid AMZ security allowed origin.");
		}
	}

	// 2. Filter Incoming HTTP Requests

	@Override
	protected void doFilterInternal(

			HttpServletRequest request,

			HttpServletResponse response,

			FilterChain filterChain)

			throws ServletException, IOException {

		// Add Security Headers

		addSecurityHeaders(response);

		// Check State-Changing Requests

		if (!isSafeMethod(request.getMethod())) {

			if (!isTrustedRequest(request)) {

				logger.warn("SECURITY BLOCK | Method: {} | Reason: Untrusted or missing request origin",
						request.getMethod());

				showAccessDeniedPage(request, response);

				return;
			}
		}

		// Continue Normal Application Execution

		filterChain.doFilter(request, response);
	}

	// 3. Configure HTTP Security Headers

	private void addSecurityHeaders(HttpServletResponse response) {

		response.setHeader("X-Content-Type-Options", "nosniff");

		response.setHeader("X-Frame-Options", "DENY");

		response.setHeader("Referrer-Policy", "same-origin");

		response.setHeader("Content-Security-Policy", "frame-ancestors 'none'; base-uri 'self'");

		response.setHeader("Cache-Control", "no-store");

		response.setHeader("Pragma", "no-cache");
	}

	// 4. Identify Safe HTTP Methods

	private boolean isSafeMethod(String method) {

		return "GET".equals(method) || "HEAD".equals(method) || "OPTIONS".equals(method);
	}

	// 5. Verify Request Origin

	private boolean isTrustedRequest(HttpServletRequest request) {

		String fetchSite = request.getHeader("Sec-Fetch-Site");

		// Reject Explicit Cross-Site Requests

		if ("cross-site".equalsIgnoreCase(fetchSite)) {

			return false;
		}

		// Prefer Origin Header

		String origin = request.getHeader("Origin");

		if (origin != null) {

			return matchesAllowedOrigin(origin, true);
		}

		// Referer Header As Fallback

		String referer = request.getHeader("Referer");

		if (referer != null) {

			return matchesAllowedOrigin(referer, false);
		}

		// Reject Requests Without Origin Information

		return false;
	}

	// 6. Compare Request With Trusted Origin

	private boolean matchesAllowedOrigin(

			String value,

			boolean originHeader) {

		try {

			URI source = URI.create(value);

			if (!isValidHttpUri(source)) {

				return false;
			}

			// Origin Header Must Contain Only An Origin

			if (originHeader && (hasPath(source) || source.getQuery() != null || source.getFragment() != null)) {

				return false;
			}

			// Compare Protocol, Hostname And Port

			return allowedOrigin.getScheme().equalsIgnoreCase(source.getScheme())

					&& allowedOrigin.getHost().equalsIgnoreCase(source.getHost())

					&& effectivePort(allowedOrigin) == effectivePort(source);

		} catch (IllegalArgumentException e) {

			return false;
		}
	}

	// 7. Validate HTTP Or HTTPS URI

	private boolean isValidHttpUri(URI uri) {

		if (uri == null || uri.getHost() == null || uri.getUserInfo() != null) {

			return false;
		}

		String scheme = uri.getScheme();

		if (!"http".equalsIgnoreCase(scheme) && !"https".equalsIgnoreCase(scheme)) {

			return false;
		}

		int port = uri.getPort();

		return port == -1 || (port >= 1 && port <= 65535);
	}

	// 8. Check Whether URI Contains A Path

	private boolean hasPath(URI uri) {

		return uri.getRawPath() != null && !uri.getRawPath().isEmpty();
	}

	// 9. Resolve Default Port

	private int effectivePort(URI uri) {

		if (uri.getPort() != -1) {

			return uri.getPort();
		}

		if ("https".equalsIgnoreCase(uri.getScheme())) {

			return 443;
		}

		return 80;
	}

	// 10. Display Custom Access Denied Page

	private void showAccessDeniedPage(

			HttpServletRequest request,

			HttpServletResponse response)

			throws ServletException, IOException {

		response.setStatus(HttpServletResponse.SC_FORBIDDEN);

		request.setAttribute("statusCode", 403);

		request.setAttribute("errorTitle", "Access Denied");

		request.setAttribute("errorMessage", "This request was blocked for security reasons.");

		request.getRequestDispatcher("/WEB-INF/views/business-error.jsp").forward(request, response);
	}

}