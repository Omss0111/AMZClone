package com.tka.controller;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.tka.model.Customer;
import com.tka.model.Product;
import com.tka.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProductController {

	private static final Logger logger = LoggerFactory.getLogger(ProductController.class);

	@Autowired
	ProductService productService;

	// 1. Display, Search, Filter And Sort Products

	@GetMapping("/products")
	public String getAllProducts(

			@RequestParam(name = "keyword", defaultValue = "") String keyword,

			@RequestParam(name = "category", defaultValue = "") String category,

			@RequestParam(name = "sort", defaultValue = "") String sort,

			Model model) {

		keyword = keyword.trim();
		category = category.trim();

		List<Product> products;

		// Search With Category

		if (!keyword.isBlank() && !category.isBlank()) {

			products = productService.searchByNameAndCategory(keyword, category);

		}

		// Search By Product Name

		else if (!keyword.isBlank()) {

			products = productService.searchProducts(keyword);

		}

		// Filter By Category

		else if (!category.isBlank()) {

			products = productService.getProductsByCategory(category);

		}

		// Display All Products

		else {

			products = productService.getAllProducts();

		}

		// Create Mutable ArrayList

		products = new ArrayList<>(products);

		// Sort Price: Low To High

		if ("lowToHigh".equals(sort)) {

			products.sort(Comparator.comparing(Product::getPrice));

			logger.debug("Products sorted by price : Low to High");

		}

		// Sort Price: High To Low

		else if ("highToLow".equals(sort)) {

			products.sort(Comparator.comparing(Product::getPrice).reversed());

			logger.debug("Products sorted by price : High to Low");

		}

		logger.debug("Total products found : {}", products.size());

		model.addAttribute("products", products);
		model.addAttribute("keyword", keyword);
		model.addAttribute("category", category);
		model.addAttribute("sort", sort);
		model.addAttribute("productCount", products.size());

		return "products";
	}

	// 2. Display Product Image

	@GetMapping("/product-image/{id}")
	public ResponseEntity<byte[]> getProductImage(@PathVariable("id") int id) {

		Product product = productService.getProductById(id);

		if (product == null || product.getImageData() == null || product.getImageType() == null) {

			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.ok().contentType(MediaType.parseMediaType(product.getImageType()))
				.header("X-Content-Type-Options", "nosniff").body(product.getImageData());
	}

	// 3. Administrator Product Management

	@GetMapping("/admin/products")
	public String manageAdminProducts(

			@RequestParam(name = "id", required = false) Integer id,

			Model model, HttpSession session) {

		return openManagementPage(id, model, session, true);
	}

	// 4. Seller Product Management

	@GetMapping("/seller/products")
	public String manageSellerProducts(

			@RequestParam(name = "id", required = false) Integer id,

			Model model, HttpSession session) {

		return openManagementPage(id, model, session, false);
	}

	// 5. Save Administrator Product

	@PostMapping("/admin/save-product")
	public String saveAdminProduct(

			@RequestParam(name = "id", required = false) Integer id,

			String name, String category, String description, BigDecimal price, Integer quantity, String imageUrl,

			HttpSession session, RedirectAttributes redirectAttributes) {

		return saveManagedProduct(id, name, category, description, price, quantity, imageUrl, session,
				redirectAttributes, true);
	}

	// 6. Save Seller Product

	@PostMapping("/seller/save-product")
	public String saveSellerProduct(

			@RequestParam(name = "id", required = false) Integer id,

			String name, String category, String description, BigDecimal price, Integer quantity, String imageUrl,

			HttpSession session, RedirectAttributes redirectAttributes) {

		return saveManagedProduct(id, name, category, description, price, quantity, imageUrl, session,
				redirectAttributes, false);
	}

	// 7. Open Product Management Page

	private String openManagementPage(Integer id, Model model, HttpSession session, boolean adminMode) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			logger.warn("Unauthorized product management access");

			return "redirect:/login-page";
		}

		if (adminMode && !productService.isAdmin(customer.getId())) {

			logger.warn("Admin access denied : Customer ID {}", customer.getId());

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not an administrator.");
		}

		if (id != null) {

			Product product = productService.getManagedProduct(id, customer.getId(), adminMode);

			model.addAttribute("editing", product);
		}

		List<Product> products = productService.getManagedProducts(customer.getId(), adminMode);

		model.addAttribute("products", products);

		model.addAttribute("categories", List.of("Electronics", "Fashion", "Home", "Accessories"));

		model.addAttribute("adminMode", adminMode);

		if (adminMode) {

			model.addAttribute("managePath", "/admin/products");

			model.addAttribute("savePath", "/admin/save-product");

		} else {

			model.addAttribute("managePath", "/seller/products");

			model.addAttribute("savePath", "/seller/save-product");
		}

		return "admin-products";
	}

	// 8. Add Or Update Managed Product

	private String saveManagedProduct(Integer id, String name, String category, String description, BigDecimal price,
			Integer quantity, String imageUrl, HttpSession session, RedirectAttributes redirectAttributes,
			boolean adminMode) {

		Customer customer = getLoggedUser(session);

		if (customer == null) {

			return "redirect:/login-page";
		}

		if (adminMode && !productService.isAdmin(customer.getId())) {

			logger.warn("Unauthorized administrator operation");

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not an administrator.");
		}

		String redirectPath;

		if (adminMode) {

			redirectPath = "redirect:/admin/products";

		} else {

			redirectPath = "redirect:/seller/products";
		}

		try {

			productService.saveProduct(id, name, category, description, price, quantity, imageUrl, customer.getId(),
					adminMode);

			redirectAttributes.addFlashAttribute("success", "Product saved successfully !!!");

		} catch (IllegalArgumentException e) {

			logger.warn("Product save failed : {}", e.getMessage());

			redirectAttributes.addFlashAttribute("error", e.getMessage());

			if (id != null) {

				return redirectPath + "?id=" + id;
			}
		}

		return redirectPath;
	}

	// 9. Get Logged In Customer

	private Customer getLoggedUser(HttpSession session) {

		return (Customer) session.getAttribute("loggedUser");
	}

}