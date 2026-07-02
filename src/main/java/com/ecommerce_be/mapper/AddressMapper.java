package com.ecommerce_be.mapper;

import org.springframework.stereotype.Component;

import com.ecommerce_be.entities.Address;
import com.ecommerce_be.request.CreateAddressRequest;
import com.ecommerce_be.response.AddressResponse;

@Component
public class AddressMapper {

    public AddressResponse toDto(Address address) {
        if (address == null) {
            return null;
        }

        return new AddressResponse(
            address.getId(),
            address.getReceiverName(),
            address.getAddressShipping(),
            address.getPhoneNumber(),
            address.getIsDefault()
        );
    }

    public Address toEntity(CreateAddressRequest request) {
        if (request == null) {
            return null;
        }

        Address address = new Address();
        address.setAddressShipping(request.addressShipping());
        address.setPhoneNumber(request.phoneNumber());
        address.setReceiverName(request.receiverName());
        return address;
    }
}