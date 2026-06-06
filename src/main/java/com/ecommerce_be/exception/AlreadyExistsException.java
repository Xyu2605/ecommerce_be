package com.ecommerce_be.exception;

public class AlreadyExistsException extends RuntimeException{
    public  AlreadyExistsException(String message){
        super(message);
    }
}
