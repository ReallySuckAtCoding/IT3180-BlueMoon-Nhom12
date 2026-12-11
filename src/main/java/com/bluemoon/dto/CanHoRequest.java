package com.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Tạo căn hộ cùng diện tích ban đầu và ngày hiệu lực (AC-006A, AC-006B). */
public record CanHoRequest(
        @NotBlank(message = "Nhập mã căn hộ.")
        @Pattern(regexp = "^[A-Za-z0-9-]{2,20}$", message = "Mã căn hộ 2–20 ký tự: chữ không dấu, số, dấu gạch ngang.")
        String maCanHo,
        @NotBlank(message = "Nhập tòa nhà.") @Size(max = 20, message = "Tòa nhà tối đa 20 ký tự.")
        String toaNha,
        @NotNull(message = "Nhập tầng.") @Min(value = 1, message = "Tầng từ 1 đến 100.") @Max(value = 100, message = "Tầng từ 1 đến 100.")
        Integer tang,
        @NotNull(message = "Nhập diện tích.")
        @DecimalMin(value = "0.01", message = "Nhập diện tích lớn hơn 0 m².")
        @DecimalMax(value = "1000.00", message = "Diện tích tối đa 1000 m².")
        @Digits(integer = 6, fraction = 2, message = "Diện tích tối đa 2 chữ số thập phân.")
        BigDecimal dienTich,
        @NotNull(message = "Nhập ngày hiệu lực.") LocalDate ngayHieuLuc,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu) {
}
