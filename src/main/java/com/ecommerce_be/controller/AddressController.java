package com.ecommerce_be.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce_be.exception.AccessDeniedException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.request.CreateAddressRequest;
import com.ecommerce_be.response.AddressResponse;
import com.ecommerce_be.response.ApiResponse;
import com.ecommerce_be.service.address.IAddressService;
import com.ecommerce_be.service.user.IUserService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/address")
public class AddressController {

    private final IAddressService addressService;
    private final IUserService userService;

    private Long getAuthenticatedUserId() {
        return userService.getAuthenticatedUser().getId();
    }

    @PostMapping("/add")
    public ResponseEntity<ApiResponse> createAddress(
            @Valid @RequestBody CreateAddressRequest request) {

        try {
            AddressResponse address = addressService.createAddress(
                    getAuthenticatedUserId(),
                    request
            );

            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(new ApiResponse("Create address success", address));

        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/my-addresses")
    public ResponseEntity<ApiResponse> getMyAddresses() {

        try {
            List<AddressResponse> addresses =
                    addressService.getAddressByUser(getAuthenticatedUserId());

            return ResponseEntity.ok(
                    new ApiResponse("Success", addresses)
            );

        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @GetMapping("/{addressId}")
    public ResponseEntity<ApiResponse> getAddressById(
            @PathVariable Long addressId) {

        try {
            AddressResponse address =
                addressService.getAddressById(addressId);

            return ResponseEntity.ok(
                new ApiResponse("Success", address)
            );

        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @PutMapping("/{addressId}")
    public ResponseEntity<ApiResponse> updateAddress(
            @PathVariable Long addressId,
            @Valid @RequestBody CreateAddressRequest request) {

        try {
            AddressResponse address = addressService.updateAddress(
                    getAuthenticatedUserId(),
                    addressId,
                    request
            );

            return ResponseEntity.ok(
                    new ApiResponse("Update address success", address)
            );

        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));

        } catch (AccessDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }

    @DeleteMapping("/{addressId}")
    public ResponseEntity<ApiResponse> deleteAddress(
            @PathVariable Long addressId) {

        try {
            addressService.deleteAddress(
                    getAuthenticatedUserId(),
                    addressId
            );

            return ResponseEntity.ok(
                    new ApiResponse("Delete address success", null)
            );

        } catch (ResourceNotFoundException e) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));

        } catch (AccessDeniedException e) {
            return ResponseEntity
                    .status(HttpStatus.FORBIDDEN)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}