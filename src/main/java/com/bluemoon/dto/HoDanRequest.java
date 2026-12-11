package com.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Tạo hộ: mã hộ và căn hộ là hai định danh riêng (QD-05, AC-006A). */
public record HoDanRequest(
        @NotBlank(message = "Nhập mã hộ.")
        @Pattern(regexp = "^[A-Za-z0-9-]{2,20}$", message = "Mã hộ 2–20 ký tự: chữ không dấu, số, dấu gạch ngang.")
        String maHo,
        @NotBlank(message = "Nhập họ tên chủ hộ.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
        String tenChuHo,
        @Pattern(regexp = "^$|^0[0-9]{9}$", message = "Số điện thoại gồm 10 chữ số, bắt đầu bằng 0.")
        String soDienThoai,
        @NotNull(message = "Chọn căn hộ.") Long canHoId,
        @NotNull(message = "Nhập ngày bắt đầu.") LocalDate ngayBatDau) {
}
