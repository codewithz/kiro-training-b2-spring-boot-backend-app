package com.hexaware.order;

import java.util.List;
import java.util.Optional;

/**
 * Service for managing {@link Order} records.
 *
 * <p>Provides CRUD operations and order-specific business logic. Delegates
 * persistence to {@link OrderRepository}.
 */
public class OrderService {

    private final OrderRepository orderRepository;

    /**
     * Constructs an {@code OrderService} with the required repository dependency.
     *
     * @param orderRepository the repository used to persist and retrieve orders
     */
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    /**
     * Persists a new order.
     *
     * @param order the order to create; must not be {@code null}
     * @return the saved {@link Order} with its generated id populated
     */
    public Order createOrder(Order order) {
        return orderRepository.save(order);
    }

    /**
     * Retrieves an order by its id.
     *
     * @param id the id of the order to look up
     * @return an {@link Optional} containing the order if found, or empty if not
     */
    public Optional<Order> getOrderById(long id) {
        return orderRepository.findById(id);
    }

    /**
     * Returns all orders in the system.
     *
     * @return a list of all {@link Order} records; never {@code null}, but may be empty
     */
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    /**
     * Returns all orders placed by a specific customer.
     *
     * @param customerId the id of the customer whose orders to retrieve
     * @return a list of orders for the given customer; never {@code null}
     */
    public List<Order> getOrdersByCustomer(int customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    /**
     * Updates the status of an existing order.
     *
     * @param id        the id of the order to update
     * @param newStatus the new status to apply
     * @return the updated {@link Order}, or {@code null} if no order with the given id exists
     */
    public Order updateOrderStatus(long id, String newStatus) {
        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(newStatus);
                    return orderRepository.save(order);
                })
                .orElse(null);
    }

    /**
     * Deletes an order by its id.
     *
     * @param id the id of the order to delete
     * @return {@code true} if the order was found and deleted;
     *         {@code false} if no order with the given id exists
     */
    public boolean deleteOrder(long id) {
        if (!orderRepository.existsById(id)) {
            return false;
        }
        orderRepository.deleteById(id);
        return true;
    }
}
