package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;

public record DangNhapRequest(
        @NotBlank(message = "Nhập tên đăng nhập.") String tenDangNhap,
        @NotBlank(message = "Nhập mật khẩu.") String matKhau) {
}
