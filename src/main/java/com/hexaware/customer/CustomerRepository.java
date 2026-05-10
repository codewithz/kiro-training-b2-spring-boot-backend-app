package com.hexaware.customer;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Customer} entities.
 *
 * <p>Extends {@link JpaRepository} to provide standard CRUD operations
 * (save, findById, findAll, deleteById, etc.) out of the box. Additional
 * query methods are declared here for customer-specific lookups.
 */
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    /**
     * Finds a customer by their email address.
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the matching customer, or empty if none found
     */
    Optional<Customer> findByEmail(String email);

    /**
     * Checks whether a customer with the given email address already exists.
     *
     * <p>Use this before creating a new customer to enforce email uniqueness
     * without loading the full entity.
     *
     * @param email the email address to check
     * @return {@code true} if a customer with that email exists; {@code false} otherwise
     */
    boolean existsByEmail(String email);

    /**
     * Finds a customer by their phone number.
     *
     * @param phone the phone number to search for
     * @return an {@link Optional} containing the matching customer, or empty if none found
     */
    Optional<Customer> findByPhone(String phone);
}
