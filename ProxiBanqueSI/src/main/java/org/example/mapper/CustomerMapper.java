package org.example.mapper;

import org.example.domain.Customer;
import org.example.dto.CustomerCreateDto;
import org.example.dto.CustomerDto;
import org.example.dto.CustomerUpdateDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", uses = AccountMapper.class, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CustomerMapper {

    CustomerDto toDto(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    Customer toEntity(CustomerCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "accounts", ignore = true)
    void updateEntity(@MappingTarget Customer target, CustomerUpdateDto dto);
}
