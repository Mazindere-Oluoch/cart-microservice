package maz.cart_microservice.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequestDTO(
        @NotNull(message = "Item ID is required")
        @Positive(message = "Item ID must be positive")
        Long itemId
) {
}
