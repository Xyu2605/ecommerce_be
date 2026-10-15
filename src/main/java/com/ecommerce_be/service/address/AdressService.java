package com.ecommerce_be.service.address;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.ecommerce_be.entities.Address;
import com.ecommerce_be.entities.User;
import com.ecommerce_be.exception.AccessDeniedException;
import com.ecommerce_be.exception.ResourceNotFoundException;
import com.ecommerce_be.mapper.AddressMapper;
import com.ecommerce_be.repository.AddressRepository;
import com.ecommerce_be.request.CreateAddressRequest;
import com.ecommerce_be.response.AddressResponse;
import com.ecommerce_be.service.user.UserService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdressService implements IAddressService{
    private final AddressRepository addressRepository;
    private final AddressMapper addressMapper;
    private final UserService userService;

    @Override
    @CacheEvict(value = "userAddresses", key = "#userId")
    public AddressResponse createAddress(Long userId, CreateAddressRequest request) {

        User user = userService.getUserEntityById(userId);

        Address address = addressMapper.toEntity(request);

        address.setUser(user);

        boolean hasAddress = addressRepository.existsByUser(user);
        address.setIsDefault(!hasAddress);

        addressRepository.save(address);

        return addressMapper.toDto(address);
    }

    @Override
    @Cacheable(value = "address", key = "#addressId")
    public AddressResponse getAddressById(Long addressId){
        Address address = addressRepository.findById(addressId)
                            .orElseThrow(()-> new ResourceNotFoundException("Adress not found"));
        
        return addressMapper.toDto(address);
    }

    @Override
    @CacheEvict(value = "userAddresses", key = "#userId")
    public List<AddressResponse> getAddressByUser(Long userId){

        List<AddressResponse> addresses = addressRepository.findByUserId(userId)
                                            .stream()
                                            .map(addressMapper :: toDto)
                                            .toList();
        return addresses;
    }

    @Override
    @CacheEvict(value = "userAddresses", key = "#userId")
    public AddressResponse updateAddress(
            Long userId,
            Long addressId,
            CreateAddressRequest request) {

        User user = userService.getUserEntityById(userId);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        // Kiểm tra địa chỉ có thuộc user không
        if (!address.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this address");
        }

        address.setReceiverName(request.receiverName());
        address.setPhoneNumber(request.phoneNumber());
        address.setAddressShipping(request.addressShipping());

        addressRepository.save(address);

        return addressMapper.toDto(address);
    }

    @Override
    @CacheEvict(value = "userAddresses", key = "#userId")
    public void deleteAddress(Long userId, Long addressId) {

        User user = userService.getUserEntityById(userId);

        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this address");
        }

        boolean wasDefault = Boolean.TRUE.equals(address.getIsDefault());

        addressRepository.delete(address);

        if (wasDefault) {
            List<Address> addresses = addressRepository.findByUserId(userId);

            if (!addresses.isEmpty()) {
                Address newDefault = addresses.get(0);
                newDefault.setIsDefault(true);
                addressRepository.save(newDefault);
            }
        }
    }
}
