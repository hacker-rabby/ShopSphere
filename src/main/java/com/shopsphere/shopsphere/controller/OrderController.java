package com.shopsphere.shopsphere.controller;

import com.shopsphere.shopsphere.dto.CreateOrderRequest;
import com.shopsphere.shopsphere.entity.Order;
import com.shopsphere.shopsphere.service.OrderService;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        Order order = orderService.placeOrder(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Order> cancelOrder(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(orderService.cancelOrder(id));
    }
}

