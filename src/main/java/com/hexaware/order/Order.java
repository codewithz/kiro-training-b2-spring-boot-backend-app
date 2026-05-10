package com.hexaware.order;

import java.time.Instant;

/**
 * Represents a customer order in the system.
 *
 * <p>Holds the core details of an order including the customer it belongs to,
 * the total amount, current status, and the timestamp when it was placed.
 */
public class Order {

    private int id;
    private int customerId;
    private double totalAmount;
    private String status;
    private Instant createdAt;

    /**
     * Constructs a new {@code Order} with all required fields.
     *
     * @param customerId  the id of the customer who placed the order
     * @param totalAmount the total monetary value of the order
     * @param status      the current status of the order (e.g. PENDING, CONFIRMED, SHIPPED)
     */
    public Order(int customerId, double totalAmount, String status) {
        this.customerId = customerId;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = Instant.now();
    }

    /**
     * Returns the unique id of this order.
     *
     * @return the order id
     */
    public int getId() {
        return id;
    }

    /**
     * Sets the unique id of this order.
     *
     * @param id the id to assign
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Returns the id of the customer who placed this order.
     *
     * @return the customer id
     */
    public int getCustomerId() {
        return customerId;
    }

    /**
     * Sets the id of the customer who placed this order.
     *
     * @param customerId the customer id to assign
     */
    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    /**
     * Returns the total monetary value of this order.
     *
     * @return the total amount
     */
    public double getTotalAmount() {
        return totalAmount;
    }

    /**
     * Sets the total monetary value of this order.
     *
     * @param totalAmount the total amount to assign; must be non-negative
     */
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    /**
     * Returns the current status of this order.
     *
     * @return the status string (e.g. {@code PENDING}, {@code CONFIRMED}, {@code SHIPPED})
     */
    public String getStatus() {
        return status;
    }

    /**
     * Sets the current status of this order.
     *
     * @param status the new status string (e.g. {@code PENDING}, {@code CONFIRMED}, {@code SHIPPED})
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Returns the timestamp at which this order was created.
     *
     * @return the creation timestamp in UTC
     */
    public Instant getCreatedAt() {
        return createdAt;
    }

    /**
     * Sets the creation timestamp of this order.
     *
     * @param createdAt the timestamp to assign; should be in UTC
     */
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", customerId=" + customerId +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
