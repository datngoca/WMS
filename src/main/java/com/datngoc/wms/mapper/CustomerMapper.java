package com.datngoc.wms.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.datngoc.wms.dto.request.CustomerRequestDTO;
import com.datngoc.wms.dto.response.CustomerResponseDTO;
import com.datngoc.wms.entity.Customer;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.IGNORE, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface CustomerMapper {
    Customer toEntity(CustomerRequestDTO request);

    void updateEntityFromDto(CustomerRequestDTO request, @MappingTarget Customer customer);

    CustomerResponseDTO toDto(Customer customer);
}
