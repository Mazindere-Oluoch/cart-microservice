package maz.cart_microservice;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import maz.cart_microservice.dto.AddCartItemRequestDTO;
import maz.cart_microservice.dto.CartResponseDTO;
import maz.cart_microservice.dto.UpdateCartItemRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {
//    Since you don't typically manually create or delete a cart, this class is not simply CRUD n' done.
//    It is catered more towards what one actually does with a cart. You can get the cart, add/remove items,
//    and change the amount of an item currently in the cart.

    private final CartService cartService;

    @GetMapping("/{userId}") //linking a cart to a user
    public ResponseEntity<ApiResponse<CartResponseDTO>> getCartByUserId(@PathVariable Long userId) {
        CartResponseDTO cartResponseDTO = cartService.getCartByUserId(userId);
        return ResponseEntity.ok(
                ApiResponse.success("Cart retrieved successfully",
                        cartResponseDTO));

    }

    @PostMapping("/{userId}") //add item to cart by user
    public ResponseEntity<ApiResponse<CartResponseDTO>> addNewCartItem(
            @PathVariable Long userId,
            @Valid
            @RequestBody AddCartItemRequestDTO requestDTO) {
        CartResponseDTO responseDTO = cartService.addCartItem(requestDTO.itemId(), userId);

        return ResponseEntity.ok(ApiResponse.success("Item added to cart successfully",
                responseDTO));

    }

    @PatchMapping("/{userId}/{cartItemId}")
    public ResponseEntity<ApiResponse<CartResponseDTO>> updateItemAmount(
            @PathVariable("userId") Long userId,
            @PathVariable("cartItemId") Long cartItemId,
            @Valid
            @RequestBody UpdateCartItemRequestDTO requestDTO) {
        CartResponseDTO responseDTO = cartService.updateAmount(userId, cartItemId, requestDTO.amount());

        return ResponseEntity.ok(ApiResponse.success("Cart item updated successfully",
                responseDTO));
        }


    @DeleteMapping("/{userId}/{cartItemId}")
    public ResponseEntity<ApiResponse<CartResponseDTO>> removeCartItem(
            @PathVariable Long cartItemId,
            @PathVariable Long userId) {
        CartResponseDTO responseDTO = cartService.removeCartItem(cartItemId, userId);

        return ResponseEntity.ok(ApiResponse.success("Item removed from cart successfully",
                responseDTO));

        }

    }


