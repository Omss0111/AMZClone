package com.tka.service;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tka.exception.ProductNotFoundException;
import com.tka.exception.InvalidQuantityException;

import com.tka.model.Product;
import com.tka.repo.ProductRepo;

@Service
public class ProductService {

	private static final Logger logger = LoggerFactory.getLogger(ProductService.class);

	@Autowired
	ProductRepo productRepo;

	@Value("${amz.admin.customer-id:0}")
	int adminCustomerId;

	// 1. Get All Products

	public List<Product> getAllProducts() {

		logger.debug("Fetching all products");

		return productRepo.findAll();
	}

	// 2. Get Product By ID

	public Product getProductById(int id) {

		logger.debug("Fetching product : ID {}", id);

		return productRepo.findById(id).orElse(null);
	}

	// 3. Search Products

	public List<Product> searchProducts(String keyword) {

		logger.debug("Searching products by keyword");

		return productRepo.findByNameContainingIgnoreCase(keyword);
	}

	// 4. Filter Products By Category

	public List<Product> getProductsByCategory(String category) {

		logger.debug("Fetching products by category");

		return productRepo.findByCategoryIgnoreCase(category);
	}

	// 5. Search By Name, Description And Category

	public List<Product> searchByNameAndCategory(String keyword, String category) {

		logger.debug("Searching products with category filter");

		return productRepo.findByNameContainingIgnoreCaseAndCategoryIgnoreCase(keyword, category);
	}

	// 6. Check Administrator

	public boolean isAdmin(int customerId) {

		return adminCustomerId > 0 && customerId == adminCustomerId;
	}

	// 7. Validate Product Management Access

	private void checkManagementAccess(int customerId, boolean adminMode) {

		if (customerId <= 0) {

			logger.warn("Unauthorized product management access");

			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
		}

		if (adminMode && !isAdmin(customerId)) {

			logger.warn("Administrator access denied : Customer ID {}", customerId);

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator access required.");
		}
	}

	// 8. Get Managed Products

	public List<Product> getManagedProducts(int customerId, boolean adminMode) {

		checkManagementAccess(customerId, adminMode);

		if (adminMode) {

			logger.debug("Fetching administrator product list");

			return productRepo.findAll();
		}

		logger.debug("Fetching seller products : Customer ID {}", customerId);

		return productRepo.findByOwnerIdOrderByIdDesc(customerId);
	}

	// 9. Check Product Ownership

	private void checkProductOwnership(Product product, int customerId, boolean adminMode) {

		checkManagementAccess(customerId, adminMode);

		if (product == null) {

			logger.warn("Product not found");

			throw new ProductNotFoundException("Product not found.");
		}

		if (!adminMode && !Objects.equals(product.getOwnerId(), customerId)) {

			logger.warn("Product ownership validation failed");

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot manage this product.");
		}
	}

	// 10. Get Managed Product

	public Product getManagedProduct(int id, int customerId, boolean adminMode) {

		checkManagementAccess(customerId, adminMode);

		Product product = productRepo.findById(id).orElse(null);

		checkProductOwnership(product, customerId, adminMode);

		return product;
	}

	// 11. Add Or Update Product

	@Transactional
	public Product saveProduct(Integer id, String name, String category, String description, BigDecimal price,
			Integer quantity, String imageUrl, int customerId, boolean adminMode) {

		checkManagementAccess(customerId, adminMode);

		logger.info("Product save requested : Customer ID {}", customerId);

		if (name == null || name.isBlank() || category == null || category.isBlank() || description == null
				|| description.isBlank()) {

			throw new IllegalArgumentException("Enter all product details.");
		}

		if (name.length() > 255 || description.length() > 255) {

			throw new IllegalArgumentException("Product details are too long.");
		}

		if (!List.of("Electronics", "Fashion", "Home", "Accessories").contains(category)) {

			throw new IllegalArgumentException("Invalid product category.");
		}

		if (price == null || price.signum() <= 0 || price.scale() > 2
				|| price.compareTo(new BigDecimal("9999999999.99")) > 0) {

			throw new IllegalArgumentException("Invalid product price.");
		}

		// Product Stock Can Be Zero, But Not Negative

		if (quantity == null || quantity < 0) {

			logger.warn("Invalid product stock quantity");

			throw new InvalidQuantityException("Product stock quantity cannot be negative.");
		}

		Product product;

		if (id == null) {

			product = new Product();

			product.setOwnerId(customerId);

		} else {

			product = productRepo.findByIdForUpdate(id);

			checkProductOwnership(product, customerId, adminMode);
		}

		// Validate Product Image URL

		if (imageUrl != null && !imageUrl.isBlank()) {

			imageUrl = imageUrl.trim();

			URI uri;

			try {

				uri = URI.create(imageUrl);

			} catch (IllegalArgumentException e) {

				throw new IllegalArgumentException("Enter a valid HTTPS image URL.");
			}

			if (imageUrl.length() > 2048 || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null
					|| uri.getUserInfo() != null) {

				throw new IllegalArgumentException("Enter a valid HTTPS image URL.");
			}

			product.setImageUrl(imageUrl);

		} else if (id == null) {

			throw new IllegalArgumentException("Please enter a product image URL.");
		}

		product.setName(name.trim());
		product.setCategory(category);
		product.setDescription(description.trim());
		product.setPrice(price);
		product.setQuantity(quantity);

		Product savedProduct = productRepo.save(product);

		logger.info("Product saved successfully : Product ID {}", savedProduct.getId());

		return savedProduct;
	}

}