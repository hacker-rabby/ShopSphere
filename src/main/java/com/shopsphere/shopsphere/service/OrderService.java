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
        Order order = new Order(OrderStatus.PENDING);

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

    @Transactional
    public Order cancelOrder(Long orderId) {
        Order order = orderRepository.findDetailedById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found with ID: " + orderId
                ));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalArgumentException(
                    "Only pending orders can be cancelled."
            );
        }

        // Aggregate quantities by product ID.
        // TreeMap ensures products are locked in ascending ID order.
        Map<Long, Long> quantitiesToRestore = new TreeMap<>();

        for (OrderItem item : order.getItems()) {
            Long productId = item.getProduct().getId();

            quantitiesToRestore.merge(
                    productId,
                    (long) item.getQuantity(),
                    Math::addExact
            );
        }

        // Lock all products and validate restoration before changing stock.
        Map<Long, Product> products = new HashMap<>();

        for (Long productId : quantitiesToRestore.keySet()) {
            Product product = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Product not found with ID: " + productId
                    ));

            long restoredStock = (long) product.getStockQuantity()
                    + quantitiesToRestore.get(productId);

            if (restoredStock > Integer.MAX_VALUE) {
                throw new IllegalArgumentException(
                        "Stock restoration exceeds the maximum allowed quantity for "
                                + product.getName()
                );
            }

            products.put(productId, product);
        }

        // Restore stock only after all products pass validation.
        for (Map.Entry<Long, Long> entry : quantitiesToRestore.entrySet()) {
            Product product = products.get(entry.getKey());

            product.setStockQuantity(
                    product.getStockQuantity() + entry.getValue().intValue()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderRepository.save(order);
    }
}
