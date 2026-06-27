package com.ecommerce_be.exception;

public class InsufficientInventoryException extends RuntimeException{
    public InsufficientInventoryException(String message){
        super(message);
    }
}
