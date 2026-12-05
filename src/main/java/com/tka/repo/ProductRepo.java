package com.tka.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.tka.model.Product;

import jakarta.persistence.LockModeType;

@Repository
public interface ProductRepo extends JpaRepository<Product, Integer> {

	// 1. Filter Products By Category

	List<Product> findByCategoryIgnoreCase(String category);

	// 2. Search By Product Name Or Description

	@Query("""
			SELECT p FROM Product p
			WHERE LOCATE(LOWER(:keyword), LOWER(p.name)) > 0
			OR LOCATE(LOWER(:keyword), LOWER(p.description)) > 0
			""")
	List<Product> findByNameContainingIgnoreCase(@Param("keyword") String name);

	// 3. Search By Name Or Description With Category

	@Query("""
			SELECT p FROM Product p
			WHERE (
			    LOCATE(LOWER(:keyword), LOWER(p.name)) > 0
			    OR LOCATE(LOWER(:keyword), LOWER(p.description)) > 0
			)
			AND LOWER(p.category) = LOWER(:category)
			""")
	List<Product> findByNameContainingIgnoreCaseAndCategoryIgnoreCase(@Param("keyword") String name,
			@Param("category") String category);

	// 4. Fetch Seller-Owned Products

	List<Product> findByOwnerIdOrderByIdDesc(Integer ownerId);

	// 5. Lock Product During Stock Updates

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Product p WHERE p.id = :id")
	Product findByIdForUpdate(@Param("id") int id);

}