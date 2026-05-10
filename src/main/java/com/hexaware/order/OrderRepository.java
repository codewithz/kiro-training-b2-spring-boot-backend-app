package com.hexaware.order;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for {@link Order} entities.
 *
 * <p>Extends {@link JpaRepository} to provide standard CRUD operations out of
 * the box. Additional query methods are declared here for order-specific lookups.
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Finds all orders placed by a specific customer.
     *
     * @param customerId the id of the customer whose orders to retrieve
     * @return a list of orders belonging to the given customer; never {@code null},
     *         but may be empty if the customer has no orders
     */
    List<Order> findByCustomerId(int customerId);

    /**
     * Finds all orders with the given status.
     *
     * @param status the order status to filter by (e.g. PENDING, CONFIRMED, SHIPPED)
     * @return a list of orders matching the given status; never {@code null}
     */
    List<Order> findByStatus(String status);
}
