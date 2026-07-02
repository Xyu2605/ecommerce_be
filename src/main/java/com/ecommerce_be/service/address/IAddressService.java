package com.ecommerce_be.service.address;

import java.util.List;

import com.ecommerce_be.request.CreateAddressRequest;
import com.ecommerce_be.response.AddressResponse;

public interface IAddressService {
    AddressResponse createAddress(Long userId, CreateAddressRequest request);
    AddressResponse getAddressById(Long addressId);
    AddressResponse updateAddress( Long userId, Long addressId, CreateAddressRequest request);
    List<AddressResponse> getAddressByUser(Long userId);
    void deleteAddress(Long userId, Long addressId);
}
