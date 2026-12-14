package com.bluemoon.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Thêm phiên bản biểu phí (MH-01, AC-011A/B). Đơn giá > 0, tối đa 2 chữ số thập phân (QD-09). */
public record BieuPhiRequest(
        @NotNull(message = "Vui lòng chọn loại phí cần cấu hình.") Long loaiPhiId,
        @NotNull(message = "Đơn giá phải là số lớn hơn 0.")
        @DecimalMin(value = "0", inclusive = false, message = "Đơn giá phải là số lớn hơn 0.")
        @Digits(integer = 10, fraction = 2, message = "Đơn giá tối đa 10 chữ số phần nguyên và 2 chữ số thập phân.")
        BigDecimal donGia,
        @NotNull(message = "Nhập ngày bắt đầu hiệu lực.") LocalDate tuNgay,
        LocalDate denNgay,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu) {
}
