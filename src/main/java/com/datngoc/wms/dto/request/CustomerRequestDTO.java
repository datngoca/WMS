package com.datngoc.wms.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CustomerRequestDTO {

    @Schema(description = "Mã khách hàng (để trống sẽ tự sinh theo định dạng KH-00001)", example = "KH-00001")
    private String code;

    @Schema(description = "Tên khách hàng", example = "Nguyễn Văn A")
    @NotBlank(message = "Tên khách hàng không được để trống")
    private String name;

    @Schema(description = "Số điện thoại", example = "0987654321")
    private String phone;

    @Schema(description = "Email khách hàng", example = "khachhang@example.com")
    private String email;

    @Schema(description = "Địa chỉ giao hàng", example = "123 Nguyễn Trãi, Quận 1, TP.HCM")
    private String address;

    @Schema(description = "Ghi chú", example = "Khách sỉ thân thiết")
    private String note;

    @Schema(description = "Trạng thái hoạt động", example = "true")
    private Boolean active;
}
