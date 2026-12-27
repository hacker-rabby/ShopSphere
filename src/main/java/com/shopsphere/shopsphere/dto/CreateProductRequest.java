package com.shopsphere.shopsphere.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public record CreateProductRequest(

        @NotBlank(message = "Product name is required")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01",
                message = "Price must be greater than zero")
        @Digits(integer = 8, fraction = 2,
                message = "Price can have at most 8 integer digits and 2 decimal places")
        BigDecimal price,

        @NotNull(message = "Stock quantity is required")
        @Min(value = 0, message = "Stock cannot be negative")
        Integer stockQuantity
) { }