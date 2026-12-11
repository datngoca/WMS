package com.datngoc.wms.controller;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.datngoc.wms.dto.request.LoginRequestDTO;
import com.datngoc.wms.dto.request.RefreshTokenRequestDTO;
import com.datngoc.wms.dto.request.RegisterRequestDTO;
import com.datngoc.wms.dto.response.AdminUserResponseDTO;
import com.datngoc.wms.dto.response.ApiResponseDTO;
import com.datngoc.wms.dto.response.LoginResponseDTO;
import com.datngoc.wms.dto.response.RegisterResponseDTO;
import com.datngoc.wms.exception.BusinessException;
import com.datngoc.wms.exception.ErrorCode;
import com.datngoc.wms.exception.SuccessCode;
import com.datngoc.wms.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Các API liên quan đến xác thực và duy trì phiên đăng nhập")
public class AuthController {
    private final MessageSource messageSource;
    private final AuthService authService;

    @Operation(summary = "Đăng nhập", description = "Xác thực tài khoản và trả về Access Token + Refresh Token")
    @PostMapping("/login")
    public ApiResponseDTO<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        LoginResponseDTO responseDTO = authService.login(request);
        Object[] args = { responseDTO.getUsername() };
        String msg = messageSource.getMessage(SuccessCode.AUTH_SUCCESS.getMessageKey(), args,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<LoginResponseDTO>builder()
                .code(SuccessCode.AUTH_SUCCESS.name())
                .message(msg)
                .data(responseDTO)
                .build();
    }

    @Operation(summary = "Làm mới Access Token", description = "Sử dụng Refresh Token hợp lệ để cấp lại cặp Access Token & Refresh Token mới")
    @PostMapping("/refresh")
    public ApiResponseDTO<LoginResponseDTO> refreshToken(@Valid @RequestBody RefreshTokenRequestDTO request) {
        LoginResponseDTO responseDTO = authService.refreshToken(request);
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<LoginResponseDTO>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(responseDTO)
                .build();
    }

    @Operation(summary = "Đăng xuất", description = "Thu hồi Refresh Token hiện tại")
    @PostMapping("/logout")
    public ApiResponseDTO<Void> logout(@RequestBody(required = false) RefreshTokenRequestDTO request) {
        if (request != null && request.getRefreshToken() != null) {
            authService.logout(request.getRefreshToken());
        }
        return ApiResponseDTO.<Void>builder()
                .code(SuccessCode.UPDATE_SUCCESS.name())
                .message("Đăng xuất thành công.")
                .build();
    }

    @Operation(summary = "Lấy thông tin tài khoản hiện tại", description = "Trả về hồ sơ người dùng đang đăng nhập")
    @GetMapping("/me")
    public ApiResponseDTO<AdminUserResponseDTO> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.AUTH_FAILED);
        }
        AdminUserResponseDTO me = authService.getCurrentUser(authentication.getName());
        String msg = messageSource.getMessage(SuccessCode.GET_SUCCESS.getMessageKey(), null,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<AdminUserResponseDTO>builder()
                .code(SuccessCode.GET_SUCCESS.name())
                .message(msg)
                .data(me)
                .build();
    }

    @Operation(summary = "Đăng ký", description = "Đăng ký tài khoản mới")
    @PostMapping("/register")
    public ApiResponseDTO<RegisterResponseDTO> register(@Valid @RequestBody RegisterRequestDTO registerRequestDTO) {
        RegisterResponseDTO responseDTO = authService.register(registerRequestDTO);
        Object[] args = { responseDTO.getUsername() };
        String msg = messageSource.getMessage(SuccessCode.REGISTER_SUCCESS.getMessageKey(), args,
                LocaleContextHolder.getLocale());

        return ApiResponseDTO.<RegisterResponseDTO>builder()
                .code(SuccessCode.REGISTER_SUCCESS.name())
                .message(msg)
                .data(responseDTO)
                .build();
    }
}
