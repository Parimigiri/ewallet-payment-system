package com.ewallet.payment.repository;

import com.ewallet.payment.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Data access layer for Customer.
 *
 * JpaRepository<Customer, Long> already gives us:
 *   save(), findById(), findAll(), deleteById(), count(), existsById()
 *
 * We only declare extra methods when we need custom queries.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Spring Data derives the SQL automatically from the method name:
    // SELECT * FROM customer WHERE email = ?
    Optional<Customer> findByEmail(String email);

    boolean existsByEmail(String email);
}
