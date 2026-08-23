package com.ecommerce_be.service.cart;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CartMapper;
import com.ecommerce_be.repository.CartItemRepository;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.service.product.ProductService;
import com.ecommerce_be.service.user.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService{

    private final CartMapper cartMapper;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;
    private final UserService userService;


    public Cart getOrCreateCart(Long userId){

        User user = userService.getUserEntityById(userId);

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    Cart savedCart = cartRepository.save(cart);
                    return savedCart;
                });
    } 

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public CartDto addItemToCart(Long userId, Long productId, int quantity){

        Cart cart = getOrCreateCart(userId);
        Product product = productService.getProductEntityById(productId);
        if(quantity > product.getInventory()){
            throw new InsufficientInventoryException("Only " + product.getInventory() + " items available!");
        }

        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                            .orElseGet(() -> {
                                CartItem newItem = new CartItem();
                                newItem.setCart(cart);
                                newItem.setProduct(product);
                                newItem.setQuantity(0);
                                newItem.setUnitPrice(product.getPrice());
                                cart.getItems().add(newItem);
                                return newItem;
                            });

        int newQuantity = cartItem.getQuantity() + quantity;
        if(newQuantity > product.getInventory()){
            throw new InsufficientInventoryException("Only " + product.getInventory() + " items available!");
        }

        cartItem.setQuantity(newQuantity);
        cartItem.setTotalPrice();
        cartItemRepository.save(cartItem);
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toDto(savedCart);
    }

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public CartDto updateItemQuantity(Long userId, Long productId, int quantity){
        
        Cart cart = getOrCreateCart(userId);

        CartItem cartItem = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), productId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Item not found in cart"));

        if(quantity <= 0){
            cart.removeItem(cartItem);
        } else{
            validateInventory(cartItem.getProduct(), quantity);
            cartItem.setQuantity(quantity);
            cartItem.setTotalPrice();
        }
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toDto(savedCart);
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public CartDto removeItem(Long userId, Long productId){
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), productId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Item not found in cart"));

        cart.removeItem(cartItem);
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toDto(savedCart);
    }

    @Override
    @Cacheable(value = "carts", key = "#userId")
    public CartDto getCartByUserId(Long userId) {

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        return cartMapper.toDto(cart);
    }

    @Override
    public Cart getCartEntityByUserId(Long userId) {
        return cartRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));
        
    }

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public void clearCart(Long userId){
        Cart cart = cartRepository.findByUserId(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Cart not found!"));
        cart.getItems().clear();
        cart.updateTotalAmount();

        cartRepository.save(cart);
    }

    private void validateInventory(Product product, int quantity) {
        if (quantity > product.getInventory()) {
            throw new InsufficientInventoryException(
                    "Only " + product.getInventory() + " items available!");
        }
    }

}
