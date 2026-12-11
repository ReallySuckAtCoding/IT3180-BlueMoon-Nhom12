package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;

public record DoiMatKhauRequest(
        @NotBlank(message = "Nhập mật khẩu hiện tại.") String matKhauHienTai,
        @NotBlank(message = "Nhập mật khẩu mới.") String matKhauMoi,
        @NotBlank(message = "Nhập lại mật khẩu mới.") String xacNhanMatKhauMoi) {
}
