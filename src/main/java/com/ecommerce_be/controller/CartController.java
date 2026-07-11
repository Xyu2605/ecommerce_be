package com.ecommerce_be.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.dto.CartDto;
import com.ecommerce_be.exception.InsufficientInventoryException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.service.cart.ICartService;
import com.ecommerce_be.service.user.IUserService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/carts")
public class CartController {
    private final ICartService cartService;
    private final IUserService userService;

    private Long getAuthentucatedUserId(){
        return userService.getAuthenticatedUser().getId();
    }

    @GetMapping("/cart")
    public ResponseEntity<ApiResponse> getCart(){
        try{
            CartDto cart = cartService.getCartByUserId(getAuthentucatedUserId());
            return ResponseEntity.ok(new ApiResponse("Success", cart));
        } catch (ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> addItemToCart(
        @RequestParam Long productId,
        @RequestParam int quantity
    ){
        try{
            CartDto cart = cartService.addItemToCart(getAuthentucatedUserId(), productId, quantity);
            return ResponseEntity.ok(new ApiResponse("Success", cart));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch(InsufficientInventoryException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ApiResponse(e.getMessage(),null));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse> updateItemQuantity(
        @RequestParam Long productId,
        @RequestParam int quantity
    ){
        try{
            CartDto cart = cartService.updateItemQuantity(getAuthentucatedUserId(), productId, quantity);
            return ResponseEntity.ok(new ApiResponse("Success", cart));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        } catch(Exception e){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse> removeItemFromCart(@RequestParam Long productId){
        try{
            CartDto cart = cartService.removeItemFromCart(getAuthentucatedUserId(), productId);
            return ResponseEntity.ok(new ApiResponse("Success", cart));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse> clearCart(){
        try {
            cartService.clearCart(getAuthentucatedUserId());
            return ResponseEntity.ok(new ApiResponse("Success", null));
        } catch(ResourceNotFoundException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
