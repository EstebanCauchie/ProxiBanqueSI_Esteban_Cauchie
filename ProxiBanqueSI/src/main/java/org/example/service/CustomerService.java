package org.example.service;

import org.example.dto.CustomerCreateDto;
import org.example.dto.CustomerDto;
import org.example.dto.CustomerUpdateDto;

import java.util.List;
import java.util.Optional;

public interface CustomerService {

    List<CustomerDto> allCustomers();

    Optional<CustomerDto> getCustomer(Long id);

    CustomerDto createCustomer(CustomerCreateDto dto);

    Optional<CustomerDto> updateCustomer(Long id, CustomerUpdateDto dto);

    boolean deleteCustomer(Long id);
}
