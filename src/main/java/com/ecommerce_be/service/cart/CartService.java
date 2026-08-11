package com.ecommerce_be.service.cart;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CartItemMapper;
import com.ecommerce_be.mapper.CartMapper;
import com.ecommerce_be.repository.CartItemRepository;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.repository.ProductRepository;
import com.ecommerce_be.repository.UserRepository;
import com.ecommerce_be.service.product.ProductService;
import com.ecommerce_be.service.user.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.val;

@Service
@RequiredArgsConstructor
public class CartService implements ICartService{

    private final CartMapper cartMapper;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductService productService;

    private CartItem createItem(Cart cart, Product product){
        CartItem newItem = new CartItem();
        newItem.setCart(cart);
        newItem.setProduct(product);
        newItem.setQuantity(0);
        newItem.setUnitPrice(product.getPrice());
        return newItem;
    }

    public Cart getOrCreateCart(Long userId){
        User user = userRepository.findById(userId)
                    .orElseThrow(()-> new ResourceNotFoundException("User not found!"));

        return cartRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    } 

    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public CartDto addItemToCart(Long userId, Long productId, int quantity){
        Cart cart = getOrCreateCart(userId);

        Product product = productService.getProductEntityById(productId);
        validateInventory(product, quantity);

        // check xem sản phẩm đã có trong cart chưa. nếu chưa thì tạo mới item trong card
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId)
                            .orElseGet(()-> {
                                CartItem newItem = createItem(cart, product);
                                cart.getItems().add(newItem);
                                return newItem;
                            });
        
        int newQuantity = cartItem.getQuantity() + quantity;
        if(newQuantity > product.getInventory()){
            throw new InsufficientInventoryException("Only " + product.getInventory() + " available");
        }

        cartItem.setQuantity(newQuantity);
        cart.updateTotalAmount();

        Cart savedCart  = cartRepository.save(cart);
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
            cart.getItems().remove(cartItem);
        } else{
            validateInventory(cartItem.getProduct(), quantity);
            cartItem.setQuantity(quantity);
        }
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toDto(savedCart);
    }
    
    @Override
    @Transactional
    @CacheEvict(value = "carts", key = "#userId")
    public CartDto removeItemFromCart(Long userId, Long productId){
        Cart cart = getOrCreateCart(userId);
        CartItem cartItem = cartItemRepository
            .findByCartIdAndProductId(cart.getId(), productId)
            .orElseThrow(() ->
                    new ResourceNotFoundException("Item not found in cart"));

        cart.getItems().remove(cartItem);
        cart.updateTotalAmount();
        Cart savedCart = cartRepository.save(cart);

        return cartMapper.toDto(savedCart);
    }

    @Override
    public CartDto getCartByUserId(Long userId) {
        return cartMapper.toDto(getCartEntityByUserId(userId));
    }

    @Override
    @Cacheable(value = "carts", key = "#userId")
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

    @Override
    @Cacheable(value = "carts", key = "#cartId")
    public Cart findById(Long cartId){
        Cart cart = cartRepository.findById(cartId)
                    .orElseThrow(()-> new ResourceNotFoundException("Cart not found"));
        return cart;
    }

    private void validateInventory(Product product, int quantity) {
        if (quantity > product.getInventory()) {
            throw new InsufficientInventoryException(
                    "Only " + product.getInventory() + " items available!");
        }
    }

}
