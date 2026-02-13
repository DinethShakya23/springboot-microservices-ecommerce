package com.ecommerce.cartservice.service;

import com.ecommerce.cartservice.client.CatalogServiceClient;
import com.ecommerce.cartservice.dto.AddToCartRequest;
import com.ecommerce.cartservice.dto.CartResponse;
import com.ecommerce.cartservice.dto.UpdateQuantityRequest;
import com.ecommerce.cartservice.exception.CartException;
import com.ecommerce.cartservice.exception.ProductNotFoundException;
import com.ecommerce.cartservice.model.Cart;
import com.ecommerce.cartservice.model.CartItem;
import com.ecommerce.cartservice.repository.CartRepository;
import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.ProductDto;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CartService {

    private final CartRepository cartRepository;
    private final CatalogServiceClient catalogServiceClient;

    /**
     * Get cart for a user
     */
    public CartResponse getCart(String userId) {
        log.debug("Getting cart for user: {}", userId);
        Cart cart = getOrCreateCart(userId);
        return mapToCartResponse(cart);
    }

    /**
     * Add item to cart
     */
    public CartResponse addItemToCart(String userId, AddToCartRequest request) {
        log.debug("Adding item to cart for user: {}. ProductId: {}, Quantity: {}", userId, request.getProductId(),
                request.getQuantity());

        // Validate product exists and get product details
        ProductDto product = validateAndGetProduct(request.getProductId());

        Cart cart = getOrCreateCart(userId);

        // Create cart item from product
        CartItem cartItem = CartItem.builder()
                .productId(product.getId())
                .productName(product.getName())
                .price(product.getPrice())
                .quantity(request.getQuantity())
                .imageUrl(product.getImageUrl())
                .unit(product.getUnit())
                .build();

        cart.addItem(cartItem);
        cart.setUpdatedAt(LocalDateTime.now());

        Cart savedCart = cartRepository.save(cart);
        log.info("Item added to cart successfully for user: {}. ProductId: {}", userId, request.getProductId());

        return mapToCartResponse(savedCart);
    }

    /**
     * Update item quantity in cart
     */
    public CartResponse updateItemQuantity(String userId, Long productId, UpdateQuantityRequest request) {
        log.debug("Updating item quantity for user: {}. ProductId: {}, New Quantity: {}", userId, productId,
                request.getQuantity());

        Cart cart = cartRepository.findById(userId).orElseThrow(() -> new CartException("Cart not found for user"));

        boolean updated = cart.updateItemQuantity(productId, request.getQuantity());
        if (!updated) {
            throw new CartException("Product not found in cart", "PRODUCT_NOT_IN_CART");
        }

        Cart savedCart = cartRepository.save(cart);
        log.info("Item quantity updated successfully for user: {}. ProductId: {}", userId, productId);

        return mapToCartResponse(savedCart);
    }

    /**
     * Remove item from cart
     */
    public CartResponse removeItem(String userId, Long productId) {
        log.debug("Removing item from cart for user: {}. ProductId: {}", userId, productId);

        Cart cart = cartRepository.findById(userId).orElseThrow(() -> new CartException("Cart not found for user"));

        boolean removed = cart.removeItem(productId);
        if (!removed) {
            throw new CartException("Product not found in cart", "PRODUCT_NOT_IN_CART");
        }

        Cart savedCart = cartRepository.save(cart);
        log.info("Item removed from cart successfully for user: {}. ProductId: {}", userId, productId);

        return mapToCartResponse(savedCart);
    }

    /**
     * Clear all items from cart
     */
    public void clearCart(String userId) {
        log.debug("Clearing cart for user: {}", userId);

        Optional<Cart> cartOptional = cartRepository.findById(userId);
        if (cartOptional.isPresent()) {
            Cart cart = cartOptional.get();
            cart.clear();
            cartRepository.save(cart);
            log.info("Cart cleared successfully for user: {}", userId);
        } else {
            log.debug("No cart found for user: {}. Nothing to clear.", userId);
        }
    }

    /**
     * Get cart item count
     */
    public int getCartItemCount(String userId) {
        log.debug("Getting cart item count for user: {}", userId);
        Optional<Cart> cartOptional = cartRepository.findById(userId);
        if (cartOptional.isPresent()) {
            return cartOptional.get().getItemCount();
        }
        return 0;
    }

    /**
     * Get or create cart for user
     */
    private Cart getOrCreateCart(String userId) {
        return cartRepository.findById(userId).orElseGet(() -> {
            log.debug("Creating new cart for user: {}", userId);
            Cart newCart = Cart.builder()
                    .userId(userId)
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();
            return cartRepository.save(newCart);
        });
    }

    /**
     * Validate product exists and is available
     */
    private ProductDto validateAndGetProduct(Long productId) {
        try {
            ApiResponse<ProductDto> response = catalogServiceClient.getProductById(productId);

            if (response == null || !response.isSuccess() || response.getData() == null) {
                log.error("Product not found or catalog service error. ProductId: {}", productId);
                throw new ProductNotFoundException(productId);
            }

            ProductDto product = response.getData();

            // Check if product is available
            if (product.getAvailable() != null && !product.getAvailable()) {
                throw new CartException("Product is not available", "PRODUCT_NOT_AVAILABLE");
            }

            return product;
        } catch (ProductNotFoundException | CartException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error fetching product from catalog service. ProductId: {}", productId, e);
            throw new CartException("Unable to validate product. Please try again later.", "CATALOG_SERVICE_ERROR");
        }
    }

    /**
     * Map Cart entity to CartResponse DTO
     */
    private CartResponse mapToCartResponse(Cart cart) {
        return CartResponse.builder()
                .userId(cart.getUserId())
                .items(cart.getItems())
                .totalAmount(cart.getTotalAmount())
                .itemCount(cart.getItemCount())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
