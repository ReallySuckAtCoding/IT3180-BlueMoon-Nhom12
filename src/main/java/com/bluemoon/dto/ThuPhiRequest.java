package com.bluemoon.dto;

import com.bluemoon.model.HinhThucThanhToan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** MH-05: thu đủ một bảng kê (QD-10). maThaoTac do trình duyệt sinh khi mở hộp thu (AC-015C, BM-NFR-012). */
public record ThuPhiRequest(
        @NotNull(message = "Chọn bảng kê cần thu.") Long bangKeId,
        @NotNull(message = "Nhập số tiền thực nhận.") BigDecimal soTien,
        @NotNull(message = "Vui lòng chọn hình thức thanh toán.") HinhThucThanhToan hinhThuc,
        @Size(max = 100, message = "Tên người nộp tối đa 100 ký tự.") String nguoiNop,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu,
        @NotBlank(message = "Thiếu mã thao tác.")
        @Pattern(regexp = "^[A-Za-z0-9-]{8,40}$", message = "Mã thao tác gồm 8–40 ký tự chữ, số hoặc dấu gạch ngang.") String maThaoTac) {
}
