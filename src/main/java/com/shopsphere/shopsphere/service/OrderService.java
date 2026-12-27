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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class OrderService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    public OrderService(ProductRepository productRepository,
                        OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public Order placeOrder(CreateOrderRequest request) {

        // Combine quantities for duplicate product IDs.
        Map<Long, Long> requestedQuantities = new TreeMap<>();

        for (OrderLineRequest item : request.items()) {

            long total = requestedQuantities.getOrDefault(
                    item.productId(), 0L
            ) + item.quantity();

            if (total > Integer.MAX_VALUE) {
                throw new IllegalArgumentException(
                        "Total requested quantity is too large"
                );
            }

            requestedQuantities.put(item.productId(), total);
        }

        // Lock and retrieve all requested products.
        Map<Long, Product> products = new HashMap<>();

        for (Long productId : requestedQuantities.keySet()) {

            Product product = productRepository
                    .findByIdForUpdate(productId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Product not found with ID: " + productId
                            ));

            products.put(productId, product);
        }

        // Validate all stock before modifying any product.
        for (Map.Entry<Long, Long> entry
                : requestedQuantities.entrySet()) {

            Product product = products.get(entry.getKey());
            long requested = entry.getValue();

            if (product.getStockQuantity() < requested) {

                throw new InsufficientStockException(
                        "Insufficient stock for " + product.getName()
                                + ". Available: " + product.getStockQuantity()
                                + ", Requested: " + requested
                );
            }
        }

        // Every product passed validation. Now reduce stock.
        for (Map.Entry<Long, Long> entry
                : requestedQuantities.entrySet()) {

            Product product = products.get(entry.getKey());

            product.setStockQuantity(
                    product.getStockQuantity()
                            - entry.getValue().intValue()
            );
        }

        // Create and save the order.
        Order order = new Order(OrderStatus.COMPLETED);

        for (OrderLineRequest item : request.items()) {

            Product product = products.get(item.productId());

            OrderItem orderItem = new OrderItem(
                    product,
                    item.quantity(),
                    product.getPrice()
            );

            order.addItem(orderItem);
        }

        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Order getOrderById(Long id) {

        return orderRepository.findDetailedById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Order not found with ID: " + id
                        ));
    }
}
