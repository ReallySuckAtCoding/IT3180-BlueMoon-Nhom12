package com.bluemoon.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Biểu mẫu đăng ký chỉ có trường hồ sơ và mật khẩu; không có vai trò/quyền (AC-001E). */
public record DangKyRequest(
        @NotBlank(message = "Nhập tên đăng nhập.")
        @Pattern(regexp = "^[A-Za-z0-9._]{4,32}$",
                message = "Tên đăng nhập 4–32 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới.")
        String tenDangNhap,
        @NotBlank(message = "Nhập họ và tên.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
        String hoTen,
        @Pattern(regexp = "^$|^0[0-9]{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String soDienThoai,
        @Email(message = "Email không đúng định dạng.") @Size(max = 120, message = "Email tối đa 120 ký tự.")
        String email,
        @NotBlank(message = "Nhập mật khẩu.") String matKhau,
        @NotBlank(message = "Nhập lại mật khẩu.") String xacNhanMatKhau) {
}
