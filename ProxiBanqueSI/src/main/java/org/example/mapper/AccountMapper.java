package org.example.mapper;

import org.example.domain.Account;
import org.example.dto.AccountCreateDto;
import org.example.dto.AccountDto;
import org.example.dto.AccountUpdateDto;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AccountMapper {

    @Mapping(target = "customerId", source = "customer.id")
    AccountDto toDto(Account account);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    Account toEntity(AccountCreateDto dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    void updateEntity(@MappingTarget Account target, AccountUpdateDto dto);
}
