package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Sửa thông tin liên hệ của hộ; mã hộ và căn hộ không đổi qua API này. */
public record CapNhatHoDanRequest(
        @NotBlank(message = "Nhập họ tên chủ hộ.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
        String tenChuHo,
        @Pattern(regexp = "^$|^0[0-9]{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String soDienThoai) {
}
