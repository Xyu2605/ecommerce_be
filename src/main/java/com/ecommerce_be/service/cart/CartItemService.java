package com.ecommerce_be.service.cart;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CartItemMapper;
import com.ecommerce_be.repository.CartItemRepository;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.repository.ProductRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService implements ICartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartService cartService;
    private final CartItemMapper cartItemMapper;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#cartId")
    public CartItemDto addItemToCart(Long cartId, Long productId, int quantity) {
        Cart cart = cartService.findById(cartId); 
        Product product = getProductById(productId);

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cartId, productId)
                .orElseGet(() -> buildNewCartItem(cart, product));

        validateInventory(product, cartItem.getQuantity() + quantity);

        cartItem.setQuantity(cartItem.getQuantity() + quantity);
        CartItem savedItem = cartItemRepository.save(cartItem);

        updateCartTotal(cart);

        return cartItemMapper.toDto(savedItem);
    }

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#cartId")
    public void removeItemFromCart(Long cartId, Long productId) {
        Cart cart = cartService.findById(cartId);
        CartItem item = getCartItemOrThrow(cartId, productId);

        cart.getItems().remove(item);
        updateCartTotal(cart);
    }

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#cartId")
    public CartItemDto updateItemQuantity(Long cartId, Long productId, int quantity) {
        Cart cart = cartService.findById(cartId);
        CartItem cartItem = getCartItemOrThrow(cartId, productId);

        validateInventory(cartItem.getProduct(), quantity);

        cartItem.setQuantity(quantity);
        CartItem savedItem = cartItemRepository.save(cartItem);
        updateCartTotal(cart);

        return cartItemMapper.toDto(savedItem);
    }

    @Override
    @Cacheable(value = "cartItems", key = "#cartId + ':' + #productId")
    public CartItemDto getCartItem(Long cartId, Long productId) {
        return cartItemRepository
                .findByCartIdAndProductId(cartId, productId)
                .map(cartItemMapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart!"));
    }

    private Product getProductById(Long productId) {
        return productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));
    }

    private CartItem getCartItemOrThrow(Long cartId, Long productId) {
        return cartItemRepository.findByCartIdAndProductId(cartId, productId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart!"));
    }

    private CartItem buildNewCartItem(Cart cart, Product product) {
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setProduct(product);
        newItem.setQuantity(0);
        newItem.setUnitPrice(product.getPrice());
        return newItem;
    }

    private void validateInventory(Product product, int quantity) {
        if (quantity > product.getInventory()) {
            throw new InsufficientInventoryException(
                    "Only " + product.getInventory() + " items available!");
        }
    }

    private void updateCartTotal(Cart cart) {
        cart.updateTotalAmount();
        cartRepository.save(cart);
    }
}