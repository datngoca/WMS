package com.datngoc.wms.controller;

import java.util.List;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datngoc.wms.dto.request.CustomerRequestDTO;
import com.datngoc.wms.dto.response.ApiResponseDTO;
import com.datngoc.wms.dto.response.CustomerResponseDTO;
import com.datngoc.wms.dto.response.OrderResponseDTO;
import com.datngoc.wms.exception.SuccessCode;
import com.datngoc.wms.service.CustomerService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@Tag(name = "Customer", description = "Các API liên quan đến quản lý khách hàng")
public class CustomerController {

    private final CustomerService customerService;
    private final MessageSource messageSource;

    @GetMapping
    @Operation(summary = "Lấy danh sách khách hàng", description = "Lấy danh sách khách hàng có phân trang và tìm kiếm")
    public ApiResponseDTO<List<CustomerResponseDTO>> getAllCustomers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "") String keyword) {
        Page<CustomerResponseDTO> customerPage = customerService.getAllCustomers(page, size, keyword);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<List<CustomerResponseDTO>>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(customerPage.getContent())
                .meta(new ApiResponseDTO.Meta(
                        customerPage.getNumber() + 1,
                        customerPage.getSize(),
                        customerPage.getTotalElements()))
                .build();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Lấy chi tiết khách hàng", description = "Lấy thông tin khách hàng theo ID")
    public ApiResponseDTO<CustomerResponseDTO> getCustomerById(@PathVariable Long id) {
        CustomerResponseDTO customer = customerService.getCustomerById(id);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<CustomerResponseDTO>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(customer)
                .build();
    }

    @GetMapping("/{id}/orders")
    @Operation(summary = "Lấy lịch sử đơn hàng của khách hàng", description = "Lấy danh sách đơn hàng thuộc về khách hàng")
    public ApiResponseDTO<List<OrderResponseDTO>> getCustomerOrders(@PathVariable Long id) {
        List<OrderResponseDTO> orders = customerService.getCustomerOrders(id);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<List<OrderResponseDTO>>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(orders)
                .build();
    }

    @PostMapping
    @Operation(summary = "Tạo khách hàng mới", description = "Thêm mới khách hàng vào hệ thống")
    public ApiResponseDTO<CustomerResponseDTO> createCustomer(@Valid @RequestBody CustomerRequestDTO request) {
        CustomerResponseDTO created = customerService.createCustomer(request);
        String msg = messageSource.getMessage(SuccessCode.CREATE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<CustomerResponseDTO>builder()
                .code(SuccessCode.CREATE_SUCCESS.name())
                .message(msg)
                .data(created)
                .build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Cập nhật khách hàng", description = "Cập nhật thông tin khách hàng theo ID")
    public ApiResponseDTO<CustomerResponseDTO> updateCustomer(
            @PathVariable Long id,
            @Valid @RequestBody CustomerRequestDTO request) {
        CustomerResponseDTO updated = customerService.updateCustomer(id, request);
        String msg = messageSource.getMessage(SuccessCode.UPDATE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<CustomerResponseDTO>builder()
                .code(SuccessCode.UPDATE_SUCCESS.name())
                .message(msg)
                .data(updated)
                .build();
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Xóa khách hàng", description = "Xóa khách hàng theo ID (vẫn giữ lại lịch sử đơn hàng)")
    public ApiResponseDTO<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        String msg = messageSource.getMessage(SuccessCode.DELETE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<Void>builder()
                .code(SuccessCode.DELETE_SUCCESS.name())
                .message(msg)
                .build();
    }
}
