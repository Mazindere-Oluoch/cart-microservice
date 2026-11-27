package maz.cart_microservice.dto;

import java.util.List;

public record CartResponseDTO(
        Long id,
        Long userId,
        List<CartItemResponseDTO> items
) {
}
