package com.shopsphere.shopsphere.service;

import com.shopsphere.shopsphere.dto.CreateOrderRequest;
import com.shopsphere.shopsphere.dto.OrderLineRequest;
import com.shopsphere.shopsphere.entity.Order;
import com.shopsphere.shopsphere.entity.OrderItem;
import com.shopsphere.shopsphere.entity.OrderStatus;
import com.shopsphere.shopsphere.entity.Product;
import com.shopsphere.shopsphere.exception.InsufficientStockException;
import com.shopsphere.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.shopsphere.repository.OrderRepository;
import com.shopsphere.shopsphere.repository.ProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private Product product;

    @BeforeEach
    void setUp() {
        product = mock(Product.class);
    }

    // ==========================================
    // ORDER PLACEMENT TESTS
    // ==========================================

    // Test 1: Successful order creation
    @Test
    void shouldCreateOrderSuccessfully() {

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(product.getPrice())
                .thenReturn(new BigDecimal("100.00"));

        when(product.getStockQuantity())
                .thenReturn(10);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new OrderLineRequest(1L, 2))
        );

        Order savedOrder = orderService.placeOrder(request);

        assertNotNull(savedOrder);
        assertEquals(OrderStatus.PENDING, savedOrder.getStatus());
        assertEquals(1, savedOrder.getItems().size());

        verify(orderRepository).save(any(Order.class));
    }

    // Test 2: Insufficient stock
    @Test
    void shouldThrowExceptionWhenStockIsInsufficient() {

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(product.getStockQuantity())
                .thenReturn(10);

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new OrderLineRequest(1L, 15))
        );

        assertThrows(
                InsufficientStockException.class,
                () -> orderService.placeOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
        verify(product, never()).setStockQuantity(anyInt());
    }

    // Test 3: Product does not exist
    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {

        when(productRepository.findByIdForUpdate(999L))
                .thenReturn(Optional.empty());

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new OrderLineRequest(999L, 2))
        );

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(request)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    // Test 4: Stock should decrease correctly
    @Test
    void shouldReduceStockAfterSuccessfulOrder() {

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(product.getPrice())
                .thenReturn(new BigDecimal("100.00"));

        when(product.getStockQuantity())
                .thenReturn(10);

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateOrderRequest request = new CreateOrderRequest(
                List.of(new OrderLineRequest(1L, 3))
        );

        orderService.placeOrder(request);

        verify(product).setStockQuantity(7);
    }

    // ==========================================
    // ORDER CANCELLATION TESTS
    // ==========================================

    // Test 5: Successful order cancellation
    @Test
    void shouldCancelOrderAndRestoreStock() {

        Order order = new Order(OrderStatus.PENDING);

        OrderItem item = mock(OrderItem.class);

        when(item.getProduct()).thenReturn(product);
        when(item.getQuantity()).thenReturn(3);

        when(product.getId()).thenReturn(1L);
        when(product.getStockQuantity()).thenReturn(7);

        order.addItem(item);

        when(orderRepository.findDetailedById(1L))
                .thenReturn(Optional.of(order));

        when(productRepository.findByIdForUpdate(1L))
                .thenReturn(Optional.of(product));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Order cancelledOrder = orderService.cancelOrder(1L);

        assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());

        verify(product).setStockQuantity(10);
        verify(orderRepository).save(order);
    }

    // Test 6: Order does not exist
    @Test
    void shouldThrowExceptionWhenCancellingNonExistingOrder() {

        when(orderRepository.findDetailedById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(999L)
        );

        verify(productRepository, never()).findByIdForUpdate(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    // Test 7: Cannot cancel a completed order
    @Test
    void shouldNotCancelCompletedOrder() {

        Order order = new Order(OrderStatus.COMPLETED);

        when(orderRepository.findDetailedById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(1L)
        );

        verify(productRepository, never()).findByIdForUpdate(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    // Test 8: Cannot cancel an already cancelled order
    @Test
    void shouldNotCancelAlreadyCancelledOrder() {

        Order order = new Order(OrderStatus.CANCELLED);

        when(orderRepository.findDetailedById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(1L)
        );

        verify(productRepository, never()).findByIdForUpdate(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }
}
