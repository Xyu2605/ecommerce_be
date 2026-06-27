package com.ecommerce_be.service.cart;

import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.stereotype.Service;

import com.ecommerce_be.dto.CartItemDto;
import com.ecommerce_be.dto.ProductDto;
import com.ecommerce_be.entities.Cart;
import com.ecommerce_be.entities.CartItem;
import com.ecommerce_be.entities.Product;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.CartItemMapper;
import com.ecommerce_be.repository.CartItemRepository;
import com.ecommerce_be.repository.CartRepository;
import com.ecommerce_be.repository.ProductRepository;
import com.ecommerce_be.service.product.IProductService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService implements ICartItemService{
    private final CartItemRepository cartItemRepository;
    private final CartItemMapper cartItemMapper;
    private final ProductRepository productRepository;
    private final CartRepository cartRepository;

    private CartItem findByCartIdAndProductId(Long cartId, Long productId){
        CartItem item = cartItemRepository.findByCartIdAndProductId(cartId, productId)
                            .orElseThrow(() -> new ResourceNotFoundException("Item not found in cart"));
        return item;
    }

    @Override
    @Transactional
    public CartItemDto addItemToCart(Long cardId, Long productId, int quantity){
        //1. Get the cart
        //2. Get the product
        //3. Check if the product already in the cart
        //4. If Yes, then increase the quantity with the requested quantity
        //5. If No, then initiate a new CartItem entry.
        Cart cart = cartRepository.findById(cardId)
                        .orElseThrow(()-> new ResourceNotFoundException("Cart not found!"));

        Product product = productRepository.findById(productId)
                                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));
        
        CartItem cartItem = cartItemRepository.findByCartIdAndProductId(cardId, productId)
                                .orElseGet(() -> {
                                    // if no init item cart to cart
                                    CartItem newItem = new CartItem();
                                    newItem.setCart(cart);
                                    newItem.setProduct(product);
                                    newItem.setQuantity(0);
                                    newItem.setTotalPrice(product.getPrice());
                                    
                                    return newItem;
                                });        
        int newQuantity = cartItem.getQuantity() + quantity;

        // check tồn kho
        if(newQuantity > product.getInventory()){
            throw new InsufficientInventoryException(
                "Only " + product.getInventory() + "items available!"
            );
        }
        cartItem.setQuantity(newQuantity);
        CartItem savedItem =  cartItemRepository.save(cartItem);

        // update amount
        cart.updateTotalAmount();
        cartRepository.save(cart);

        return cartItemMapper.toDto(savedItem);
    }
    
    @Override
    @Transactional
    public void removeItemFromCart(Long cardId, Long productId){
        Cart cart = cartRepository.findById(cardId)
                .orElseThrow(()-> new ResourceNotFoundException("Cart not found!"));

        CartItem item = findByCartIdAndProductId(cardId, productId);
        
        
    }
}
