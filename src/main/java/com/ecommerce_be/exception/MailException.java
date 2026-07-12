package com.ecommerce_be.exception;

public class MailException extends RuntimeException{
    public MailException(String message){
        super(message);
    }
}
