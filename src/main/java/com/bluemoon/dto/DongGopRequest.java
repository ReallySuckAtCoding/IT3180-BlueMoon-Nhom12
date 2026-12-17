package com.bluemoon.dto;

import com.bluemoon.model.HinhThucThanhToan;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/** MH-06: ghi nhận một khoản đóng góp của một hộ cho một đợt (QD-11). */
public record DongGopRequest(
        @NotNull(message = "Vui lòng chọn đợt đóng góp.") Long dotDongGopId,
        @NotNull(message = "Vui lòng chọn hộ gia đình đóng góp.") Long hoDanId,
        @NotNull(message = "Số tiền đóng góp tự nguyện phải lớn hơn 0 đồng.") BigDecimal soTien,
        @NotNull(message = "Vui lòng chọn hình thức thanh toán.") HinhThucThanhToan hinhThuc,
        @Size(max = 100, message = "Tên người nộp tối đa 100 ký tự.") String nguoiNop,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu,
        @NotBlank(message = "Thiếu mã thao tác.")
        @Pattern(regexp = "^[A-Za-z0-9-]{8,40}$", message = "Mã thao tác gồm 8–40 ký tự chữ, số hoặc dấu gạch ngang.") String maThaoTac) {
}
