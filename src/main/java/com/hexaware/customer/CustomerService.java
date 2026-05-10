package com.hexaware.customer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * In-memory service for managing {@link Customer} records.
 *
 * <p>Provides CRUD operations backed by a {@link HashMap}. Each customer is
 * assigned a unique integer id on creation using an auto-incrementing counter.
 * Data is not persisted across application restarts.
 */
public class CustomerService {

    private final Map<Integer, Customer> customerRepository = new HashMap<>();
    private int idCounter = 1;

    /**
     * Creates a new customer, assigns it the next available id, and stores it
     * in the in-memory map.
     *
     * @param customer the customer to create; its id will be overwritten with
     *                 the next auto-incremented value
     * @return the same {@code customer} instance after its id has been set
     */
    public Customer createCustomer(Customer customer) {
        customer.setId(idCounter++);
        customerRepository.put(customer.getId(), customer);
        return customer;
    }

    /**
     * Retrieves a customer by its id.
     *
     * @param id the id of the customer to look up
     * @return the {@link Customer} stored under the given id, or {@code null}
     *         if no customer with that id exists in the store
     */
    public Customer getCustomerById(int id) {
        return customerRepository.get(id);
    }

    /**
     * Returns all customers currently held in the in-memory store.
     *
     * @return a new {@link List} containing every stored {@link Customer};
     *         never {@code null}, but may be empty if no customers have been
     *         created yet
     */
    public List<Customer> getAllCustomers() {
        return new ArrayList<>(customerRepository.values());
    }

    /**
     * Replaces the customer stored under the given id with the provided data.
     *
     * <p>If a customer with the given id exists, stamps {@code id} onto
     * {@code updatedCustomer} and overwrites the existing entry. Any id value
     * already present on {@code updatedCustomer} is ignored.
     *
     * @param id              the id of the customer to update
     * @param updatedCustomer the new customer data to store under {@code id}
     * @return the updated {@link Customer} instance with its id set to {@code id},
     *         or {@code null} if no customer with the given id exists
     */
    public Customer updateCustomer(int id, Customer updatedCustomer) {
        if (!customerRepository.containsKey(id)) {
            return null;
        }
        updatedCustomer.setId(id);
        customerRepository.put(id, updatedCustomer);
        return updatedCustomer;
    }

    /**
     * Removes the customer with the given id from the in-memory store.
     *
     * @param id the id of the customer to delete
     * @return {@code true} if the customer was found and removed;
     *         {@code false} if no customer with the given id exists
     */
    public boolean deleteCustomer(int id) {
        if (!customerRepository.containsKey(id)) {
            return false;
        }
        customerRepository.remove(id);
        return true;
    }

}
