package com.bluemoon.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Chỉ cho sửa họ tên, SĐT, email của chính mình (AC-004A). Trường khác bị từ chối (AC-004C). */
public record CapNhatHoSoRequest(
        @NotBlank(message = "Họ tên không được để trống.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
        String hoTen,
        @Pattern(regexp = "^$|^0[0-9]{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String soDienThoai,
        @Email(message = "Email không đúng định dạng.") @Size(max = 120, message = "Email tối đa 120 ký tự.")
        String email) {
}
