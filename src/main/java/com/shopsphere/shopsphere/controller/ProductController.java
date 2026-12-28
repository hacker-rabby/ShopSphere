package com.shopsphere.shopsphere.controller;

import com.shopsphere.shopsphere.dto.CreateProductRequest;
import com.shopsphere.shopsphere.entity.Product;
import com.shopsphere.shopsphere.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@Validated
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            @Valid @RequestBody CreateProductRequest request) {

        Product product = productService.createProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(product);
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long id) {

        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping("/{id}/stock")
    public ResponseEntity<Map<String, Object>> getProductStock(
            @PathVariable Long id) {

        Integer stock = productService.getStockByProductId(id);

        return ResponseEntity.ok(Map.of(
                "productId", id,
                "stockQuantity", stock
        ));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<Product>> getLowStockProducts(
            @RequestParam(defaultValue = "5")
            @Min(value = 0, message = "Threshold cannot be negative")
            Integer threshold) {

        return ResponseEntity.ok(
                productService.getLowStockProducts(threshold)
        );
    }
}
