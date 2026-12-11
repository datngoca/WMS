package com.datngoc.wms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RefreshTokenRequestDTO {
    @Schema(description = "Refresh Token dùng để cấp mới Access Token")
    @NotBlank(message = "Refresh token không được để trống")
    private String refreshToken;
}
