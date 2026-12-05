package com.tka.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import com.tka.model.PurchaseOrder;

import jakarta.persistence.LockModeType;

@Repository
public interface OrderRepo extends JpaRepository<PurchaseOrder, Integer> {

	// 1. Get Orders Of A Particular Customer

	List<PurchaseOrder> findByCustomerIdOrderByIdDesc(int customerId);

	// 2. Find Customer's Specific Order

	PurchaseOrder findByIdAndCustomerId(int id, int customerId);

	// 3. Get All Customer Orders For Administrator

	List<PurchaseOrder> findAllByOrderByIdDesc();

	// 4. Lock Order During Administrator Status Update

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT o FROM PurchaseOrder o
			WHERE o.id = :id
			""")
	PurchaseOrder findByIdForUpdate(@Param("id") int id);

	// 5. Lock Customer Order During Cancellation

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("""
			SELECT o FROM PurchaseOrder o
			WHERE o.id = :id
			AND o.customerId = :customerId
			""")
	PurchaseOrder findByIdAndCustomerIdForUpdate(@Param("id") int id, @Param("customerId") int customerId);

}