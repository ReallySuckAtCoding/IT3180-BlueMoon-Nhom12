package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Tạo đợt đóng góp tự nguyện (MH-02, AC-012A). Mã đợt do hệ thống sinh. */
public record DotDongGopRequest(
        @NotBlank(message = "Vui lòng nhập tên đợt đóng góp tự nguyện.") @Size(max = 150, message = "Tên đợt tối đa 150 ký tự.") String ten,
        @NotBlank(message = "Vui lòng nhập mục đích của đợt vận động.") @Size(max = 1000, message = "Mục đích tối đa 1000 ký tự.") String mucDich,
        @NotNull(message = "Nhập ngày bắt đầu.") LocalDate tuNgay,
        @NotNull(message = "Nhập ngày kết thúc.") LocalDate denNgay,
        // Sprint 5 (MH-10): mục tiêu tiền, không bắt buộc; số nguyên đồng, > 0
        @jakarta.validation.constraints.DecimalMin(value = "1", message = "Mục tiêu phải lớn hơn 0 đồng.")
        @jakarta.validation.constraints.Digits(integer = 14, fraction = 0, message = "Mục tiêu là số đồng nguyên, tối đa 14 chữ số.")
        java.math.BigDecimal mucTieu) {
}
