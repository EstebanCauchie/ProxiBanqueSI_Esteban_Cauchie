package org.example.mapper;

import org.example.domain.TransferResult;
import org.example.dto.TransferResultDto;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface TransferResultMapper {

    TransferResultDto toDto(TransferResult transferResult);
}
