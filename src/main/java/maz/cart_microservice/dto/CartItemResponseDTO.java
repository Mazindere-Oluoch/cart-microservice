package maz.cart_microservice.dto;

public record CartItemResponseDTO(
        /*Notice that we're returning itemId, not the complete item details.
        Those details belong to Item MS. We can enrich the response with item names,
        prices and images later by communicating with Item MS.*/
        Long id,
        Long itemId,
        Integer amount
) {
}
