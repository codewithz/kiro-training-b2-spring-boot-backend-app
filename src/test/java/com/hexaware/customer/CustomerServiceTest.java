package com.hexaware.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // -------------------------------------------------------------------------
    // createCustomer
    // -------------------------------------------------------------------------

    @Test
    void createCustomer_withValidCustomer_assignsIncrementingId() {
        // Arrange
        Customer customer = new Customer("Jane", "Smith", "jane@example.com", "555-0100");

        // Act
        Customer result = customerService.createCustomer(customer);

        // Assert
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getFirstName()).isEqualTo("Jane");
        assertThat(result.getEmail()).isEqualTo("jane@example.com");
    }

    @Test
    void createCustomer_withMultipleCustomers_assignsUniqueIds() {
        // Arrange
        Customer first  = new Customer("Jane", "Smith", "jane@example.com", "555-0100");
        Customer second = new Customer("John", "Doe",   "john@example.com", "555-0101");

        // Act
        Customer createdFirst  = customerService.createCustomer(first);
        Customer createdSecond = customerService.createCustomer(second);

        // Assert
        assertThat(createdFirst.getId()).isEqualTo(1);
        assertThat(createdSecond.getId()).isEqualTo(2);
        assertThat(createdFirst.getId()).isNotEqualTo(createdSecond.getId());
    }

    // -------------------------------------------------------------------------
    // getCustomerById
    // -------------------------------------------------------------------------

    @Test
    void getCustomerById_whenCustomerExists_returnsCustomer() {
        // Arrange
        Customer customer = new Customer("Alice", "Brown", "alice@example.com", "555-0200");
        customerService.createCustomer(customer);

        // Act
        Customer result = customerService.getCustomerById(1);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo("alice@example.com");
    }

    @Test
    void getCustomerById_whenCustomerDoesNotExist_returnsNull() {
        // Arrange — empty store

        // Act
        Customer result = customerService.getCustomerById(99);

        // Assert
        assertThat(result).isNull();
    }

    // -------------------------------------------------------------------------
    // getAllCustomers
    // -------------------------------------------------------------------------

    @Test
    void getAllCustomers_whenStoreIsEmpty_returnsEmptyList() {
        // Arrange — empty store

        // Act
        List<Customer> result = customerService.getAllCustomers();

        // Assert
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();
    }

    @Test
    void getAllCustomers_whenCustomersExist_returnsAllCustomers() {
        // Arrange
        customerService.createCustomer(new Customer("Jane", "Smith", "jane@example.com", "555-0100"));
        customerService.createCustomer(new Customer("John", "Doe",   "john@example.com", "555-0101"));

        // Act
        List<Customer> result = customerService.getAllCustomers();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Customer::getEmail)
                .containsExactlyInAnyOrder("jane@example.com", "john@example.com");
    }

    // -------------------------------------------------------------------------
    // updateCustomer
    // -------------------------------------------------------------------------

    @Test
    void updateCustomer_whenCustomerExists_updatesAndReturnsCustomer() {
        // Arrange
        customerService.createCustomer(new Customer("Jane", "Smith", "jane@example.com", "555-0100"));
        Customer updated = new Customer("Jane", "Jones", "jane.jones@example.com", "555-0199");

        // Act
        Customer result = customerService.updateCustomer(1, updated);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getLastName()).isEqualTo("Jones");
        assertThat(result.getEmail()).isEqualTo("jane.jones@example.com");
        assertThat(customerService.getCustomerById(1).getEmail()).isEqualTo("jane.jones@example.com");
    }

    @Test
    void updateCustomer_whenCustomerDoesNotExist_returnsNull() {
        // Arrange — empty store
        Customer updated = new Customer("Ghost", "User", "ghost@example.com", "555-0000");

        // Act
        Customer result = customerService.updateCustomer(99, updated);

        // Assert
        assertThat(result).isNull();
    }

    // -------------------------------------------------------------------------
    // deleteCustomer
    // -------------------------------------------------------------------------

    @Test
    void deleteCustomer_whenCustomerExists_returnsTrueAndRemovesCustomer() {
        // Arrange
        customerService.createCustomer(new Customer("Jane", "Smith", "jane@example.com", "555-0100"));

        // Act
        boolean deleted = customerService.deleteCustomer(1);

        // Assert
        assertThat(deleted).isTrue();
        assertThat(customerService.getCustomerById(1)).isNull();
        assertThat(customerService.getAllCustomers()).isEmpty();
    }

    @Test
    void deleteCustomer_whenCustomerDoesNotExist_returnsFalse() {
        // Arrange — empty store

        // Act
        boolean deleted = customerService.deleteCustomer(99);

        // Assert
        assertThat(deleted).isFalse();
    }
}
