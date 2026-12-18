package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.Customer;
import org.example.dto.CustomerCreateDto;
import org.example.dto.CustomerDto;
import org.example.dto.CustomerUpdateDto;
import org.example.mapper.CustomerMapper;
import org.example.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository repository;
    private final CustomerMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<CustomerDto> allCustomers() {
        List<Customer> customers = repository.findAll();
        List<CustomerDto> dtos = new ArrayList<>(customers.size());
        for (int i = 0; i < customers.size(); i++) {
            dtos.add(mapper.toDto(customers.get(i)));
        }
        return dtos;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CustomerDto> getCustomer(Long id) {
        return repository.findById(id).map(customer -> mapper.toDto(customer));
    }

    @Override
    @Transactional
    public CustomerDto createCustomer(CustomerCreateDto dto) {
        Customer entity = mapper.toEntity(dto);
        Customer saved = repository.save(entity);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public Optional<CustomerDto> updateCustomer(Long id, CustomerUpdateDto dto) {
        return repository.findById(id).map(existing -> {
            mapper.updateEntity(existing, dto);
            return mapper.toDto(existing);
        });
    }

    @Override
    @Transactional
    public boolean deleteCustomer(Long id) {
        Optional<Customer> existing = repository.findById(id);
        if (existing.isEmpty()) {
            return false;
        }
        repository.delete(existing.get());
        return true;
    }
}
