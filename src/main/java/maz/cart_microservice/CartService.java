package maz.cart_microservice;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import maz.cart_microservice.dto.CartItemResponseDTO;
import maz.cart_microservice.dto.CartResponseDTO;
import maz.cart_microservice.entity.Cart;
import maz.cart_microservice.entity.CartItem;
import maz.cart_microservice.exception.ResourceNotFoundException;
import maz.cart_microservice.exception.ServiceCommunicationException;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final RestTemplate restTemplate;

    //communicating w other MS
    private void validateUser(Long userId){
        try {
            restTemplate.getForEntity(
                "http://USER-MICROSERVICE/user/{id}", // MS name & endpoint
                Object.class, // expected res type
                userId
        );
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("User not found with ID: " + userId);
        } catch (RestClientException ex) {
            throw new ServiceCommunicationException("Unable to communicate with User MS", ex);

        }
    }

    private void validateItem(Long itemId){
        try {
            restTemplate.getForEntity(
                "http://ITEM-MICROSERVICE/item/{id}",
                Object.class, // we use obj.class- only want to verify the user/item exists. We don't need their full details yet.
                    itemId);
        } catch (HttpClientErrorException.NotFound ex) {
            throw new ResourceNotFoundException("Item not found with ID: " + itemId
        );
        } catch (RestClientException ex) {
            throw new ServiceCommunicationException("Unable to communicate with Item MS", ex);
        }
    }


    public CartResponseDTO getCartByUserId(Long userId) {
//        check whether user exists in user MS
        validateUser(userId);

//        get existing cart or create a new one
        Cart cart = cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(
                        Cart.builder()
                                .userId(userId).build()));

        return mapToCartResponse(cart);
    }

    @Transactional // add item to cart
    public CartResponseDTO addCartItem(Long itemId, Long userId) {
        validateItem(itemId);

        //get user's cart
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new ResourceNotFoundException("Cart not found for user ID: " + userId));

        for (CartItem item : cart.getItems()) { //cart item objs in a cart
            if (item.getItemId().equals(itemId)) { // checks whether the item being added already exists in the cart
                item.setAmount(item.getAmount() + 1); //if it exists, increment its qty //todo impl this in my ecommerce
                return mapToCartResponse(cartRepository.save(cart));
            }
        }
        //add item in cart if it doesn't already exist
        cart.addCartItem(itemId);
        return mapToCartResponse(cartRepository.save(cart));
    }

    @Transactional
    public CartResponseDTO updateAmount(Long userId, Long cartItemId, Integer amount) { //updates qty of an existing cart item

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID: " + userId));

        CartItem cartItem = cart.getItems()
                .stream()
                .filter(item -> item.getId().equals(cartItemId)) //todo revisit these collections methods
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with ID: " + cartItemId));
        cartItem.setAmount(amount);
        return mapToCartResponse(cart);
    }

    @Transactional
    public CartResponseDTO removeCartItem(Long cartItemId, Long userId) { //delete cart item from a cart
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for user ID: " + userId));
        boolean removed = cart.removeCartItem(cartItemId);
        if (!removed) {
            throw new ResourceNotFoundException("Cart item not found with ID: " + cartItemId);
        }
        return mapToCartResponse(cart);
    }

    //converting Cart entity to CartResponseDTO
    private CartResponseDTO mapToCartResponse(Cart cart) {
        List<CartItemResponseDTO> items = cart.getItems()
                .stream() //todo learn this Stream API
                .map(item -> new CartItemResponseDTO(
                        item.getId(),
                        item.getItemId(),
                        item.getAmount()
                )).toList();

        return new CartResponseDTO(cart.getId(),
                cart.getUserId(),
                items
        );

    }
}
