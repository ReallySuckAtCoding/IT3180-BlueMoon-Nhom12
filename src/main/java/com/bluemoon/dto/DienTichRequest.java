package com.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Cập nhật diện tích cho kỳ sau: tạo phiên bản mới, giữ phiên bản cũ (AC-006C). */
public record DienTichRequest(
        @NotNull(message = "Nhập diện tích.")
        @DecimalMin(value = "0.01", message = "Nhập diện tích lớn hơn 0 m².")
        @DecimalMax(value = "1000.00", message = "Diện tích tối đa 1000 m².")
        @Digits(integer = 6, fraction = 2, message = "Diện tích tối đa 2 chữ số thập phân.")
        BigDecimal dienTich,
        @NotNull(message = "Nhập ngày hiệu lực.") LocalDate ngayHieuLuc) {
}
