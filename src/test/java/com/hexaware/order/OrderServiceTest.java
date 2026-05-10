package com.hexaware.order;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Order sampleOrder;

    @BeforeEach
    void setUp() {
        sampleOrder = new Order(1, 99.99, "PENDING");
        sampleOrder.setId(1);
    }

    // -------------------------------------------------------------------------
    // createOrder
    // -------------------------------------------------------------------------

    @Test
    void createOrder_withValidOrder_returnsSavedOrder() {
        // Arrange
        Order newOrder = new Order(1, 49.99, "PENDING");
        when(orderRepository.save(newOrder)).thenReturn(sampleOrder);

        // Act
        Order result = orderService.createOrder(newOrder);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getStatus()).isEqualTo("PENDING");
        verify(orderRepository).save(newOrder);
    }

    // -------------------------------------------------------------------------
    // getOrderById
    // -------------------------------------------------------------------------

    @Test
    void getOrderById_whenOrderExists_returnsOrder() {
        // Arrange
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));

        // Act
        Optional<Order> result = orderService.getOrderById(1L);

        // Assert
        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(1);
        assertThat(result.get().getCustomerId()).isEqualTo(1);
    }

    @Test
    void getOrderById_whenOrderNotFound_returnsEmptyOptional() {
        // Arrange
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Optional<Order> result = orderService.getOrderById(99L);

        // Assert
        assertThat(result).isEmpty();
    }

    // -------------------------------------------------------------------------
    // getAllOrders
    // -------------------------------------------------------------------------

    @Test
    void getAllOrders_whenOrdersExist_returnsAllOrders() {
        // Arrange
        Order secondOrder = new Order(2, 150.00, "CONFIRMED");
        secondOrder.setId(2);
        when(orderRepository.findAll()).thenReturn(List.of(sampleOrder, secondOrder));

        // Act
        List<Order> result = orderService.getAllOrders();

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result).extracting(Order::getStatus).containsExactly("PENDING", "CONFIRMED");
    }

    @Test
    void getAllOrders_whenNoOrders_returnsEmptyList() {
        // Arrange
        when(orderRepository.findAll()).thenReturn(List.of());

        // Act
        List<Order> result = orderService.getAllOrders();

        // Assert
        assertThat(result).isEmpty();
    }

    // -------------------------------------------------------------------------
    // getOrdersByCustomer
    // -------------------------------------------------------------------------

    @Test
    void getOrdersByCustomer_whenCustomerHasOrders_returnsOrders() {
        // Arrange
        when(orderRepository.findByCustomerId(1)).thenReturn(List.of(sampleOrder));

        // Act
        List<Order> result = orderService.getOrdersByCustomer(1);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getCustomerId()).isEqualTo(1);
    }

    @Test
    void getOrdersByCustomer_whenCustomerHasNoOrders_returnsEmptyList() {
        // Arrange
        when(orderRepository.findByCustomerId(42)).thenReturn(List.of());

        // Act
        List<Order> result = orderService.getOrdersByCustomer(42);

        // Assert
        assertThat(result).isEmpty();
    }

    // -------------------------------------------------------------------------
    // updateOrderStatus
    // -------------------------------------------------------------------------

    @Test
    void updateOrderStatus_whenOrderExists_updatesAndReturnsOrder() {
        // Arrange
        Order updatedOrder = new Order(1, 99.99, "CONFIRMED");
        updatedOrder.setId(1);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenReturn(updatedOrder);

        // Act
        Order result = orderService.updateOrderStatus(1L, "CONFIRMED");

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getStatus()).isEqualTo("CONFIRMED");
        verify(orderRepository).save(sampleOrder);
    }

    @Test
    void updateOrderStatus_whenOrderNotFound_returnsNull() {
        // Arrange
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        Order result = orderService.updateOrderStatus(99L, "CONFIRMED");

        // Assert
        assertThat(result).isNull();
        verify(orderRepository, never()).save(any());
    }

    // -------------------------------------------------------------------------
    // deleteOrder
    // -------------------------------------------------------------------------

    @Test
    void deleteOrder_whenOrderExists_returnsTrueAndDeletes() {
        // Arrange
        when(orderRepository.existsById(1L)).thenReturn(true);
        doNothing().when(orderRepository).deleteById(1L);

        // Act
        boolean result = orderService.deleteOrder(1L);

        // Assert
        assertThat(result).isTrue();
        verify(orderRepository).deleteById(1L);
    }

    @Test
    void deleteOrder_whenOrderNotFound_returnsFalse() {
        // Arrange
        when(orderRepository.existsById(99L)).thenReturn(false);

        // Act
        boolean result = orderService.deleteOrder(99L);

        // Assert
        assertThat(result).isFalse();
        verify(orderRepository, never()).deleteById(any());
    }
}
