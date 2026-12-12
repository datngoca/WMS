package com.datngoc.wms.controller;

import java.util.List;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.datngoc.wms.dto.request.OrderRequestDTO;
import com.datngoc.wms.dto.response.ApiResponseDTO;
import com.datngoc.wms.dto.response.OrderResponseDTO;
import com.datngoc.wms.entity.Order;
import com.datngoc.wms.exception.BusinessException;
import com.datngoc.wms.exception.ErrorCode;
import com.datngoc.wms.exception.SuccessCode;
import com.datngoc.wms.mapper.OrderMapper;
import com.datngoc.wms.service.OrderService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Order", description = "Các API liên quan đơn hàng / lịch sử bán hàng")
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final MessageSource messageSource;

    @Operation(summary = "Tạo đơn hàng tại quầy POS (Admin)", description = "API dành riêng cho Quản trị viên tạo đơn bán hàng tại quầy POS, tự động trừ tồn kho và ghi nhận lịch sử xuất kho")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tạo đơn hàng thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu gửi lên không hợp lệ hoặc không đủ tồn kho"),
            @ApiResponse(responseCode = "403", description = "Chỉ Quản trị viên mới được phép dùng POS"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy sản phẩm")
    })
    @PostMapping
    public ApiResponseDTO<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
        Order order = orderService.createOrder(request);
        String msg = messageSource.getMessage(SuccessCode.CREATE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<OrderResponseDTO>builder()
                .code(SuccessCode.CREATE_SUCCESS.name())
                .message(msg)
                .data(orderMapper.toDto(order))
                .build();
    }

    @Operation(summary = "Khách hàng đặt mua hàng trên cửa hàng online", description = "API đặt mua hàng dành cho khách lẻ và khách hàng đã đăng nhập. Tài khoản Quản trị viên (ROLE_ADMIN) bị chặn không được đặt mua hàng.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Đặt hàng thành công"),
            @ApiResponse(responseCode = "400", description = "Dữ liệu gửi lên không hợp lệ hoặc không đủ tồn kho"),
            @ApiResponse(responseCode = "403", description = "Tài khoản Quản trị viên không được phép mua hàng tại cửa hàng")
    })
    @PostMapping("/shop")
    public ApiResponseDTO<OrderResponseDTO> createShopOrder(
            @Valid @RequestBody OrderRequestDTO request,
            Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            boolean isAdmin = authentication.getAuthorities().stream()
                    .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
            if (isAdmin) {
                throw new AccessDeniedException(
                        "Tài khoản Quản trị viên không được phép mua hàng tại cửa hàng.");
            }
        }
        Order order = orderService.createOrder(request);
        String msg = messageSource.getMessage(SuccessCode.CREATE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<OrderResponseDTO>builder()
                .code(SuccessCode.CREATE_SUCCESS.name())
                .message(msg)
                .data(orderMapper.toDto(order))
                .build();
    }

    @Operation(summary = "Lấy danh sách đơn hàng", description = "API dùng để lấy danh sách lịch sử bán hàng (có phân trang)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy danh sách thành công")
    })
    @GetMapping
    public ApiResponseDTO<List<OrderResponseDTO>> getAllOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<OrderResponseDTO> orderPage = orderService.getAllOrders(page, size);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<List<OrderResponseDTO>>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(orderPage.getContent())
                .meta(new ApiResponseDTO.Meta(
                        orderPage.getNumber() + 1,
                        orderPage.getSize(),
                        (int) orderPage.getTotalElements()))
                .build();
    }

    @Operation(summary = "Lấy lịch sử đơn hàng của tài khoản đang đăng nhập (D2C)")
    @GetMapping("/my")
    public ApiResponseDTO<List<OrderResponseDTO>> getMyOrders(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.AUTH_FAILED);
        }
        List<OrderResponseDTO> orders = orderService.getOrdersForUsername(authentication.getName());
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<List<OrderResponseDTO>>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(orders)
                .build();
    }

    @Operation(summary = "Tra cứu đơn hàng theo mã đơn (ORD-*)")
    @GetMapping("/track/{orderCode}")
    public ApiResponseDTO<OrderResponseDTO> trackOrder(@PathVariable String orderCode) {
        OrderResponseDTO order = orderService.trackOrderByCode(orderCode);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<OrderResponseDTO>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(order)
                .build();
    }

    @Operation(summary = "Lấy chi tiết đơn hàng", description = "API dùng để lấy chi tiết một đơn hàng theo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lấy chi tiết đơn hàng thành công"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng")
    })
    @GetMapping("/{id}")
    public ApiResponseDTO<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        OrderResponseDTO order = orderService.getOrderById(id);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<OrderResponseDTO>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(order)
                .build();
    }

    @Operation(summary = "Hủy đơn hàng", description = "API dùng để hủy đơn hàng và hoàn lại số lượng tồn kho")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Hủy đơn hàng thành công"),
            @ApiResponse(responseCode = "400", description = "Đơn hàng không thể hủy"),
            @ApiResponse(responseCode = "404", description = "Không tìm thấy đơn hàng")
    })
    @PutMapping("/{id}/cancel")
    public ApiResponseDTO<OrderResponseDTO> cancelOrder(@PathVariable Long id) {
        Order order = orderService.cancelOrder(id);
        String msg = messageSource.getMessage(SuccessCode.UPDATE_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<OrderResponseDTO>builder()
                .code(SuccessCode.UPDATE_SUCCESS.name())
                .message(msg)
                .data(orderMapper.toDto(order))
                .build();
    }
}
