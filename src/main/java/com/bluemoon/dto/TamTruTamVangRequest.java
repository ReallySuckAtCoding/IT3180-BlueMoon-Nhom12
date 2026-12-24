package com.bluemoon.dto;

import com.bluemoon.model.LoaiTamTruTamVang;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** Khoảng đóng [tuNgay, denNgay] – tính cả ngày cuối (Sprint 5, LG-21); denNgay trống = chưa xác định ngày kết thúc (AC-009A). */
public record TamTruTamVangRequest(
        @NotNull(message = "Chọn nhân khẩu.") Long nhanKhauId,
        @NotNull(message = "Chọn loại tạm trú hoặc tạm vắng.") LoaiTamTruTamVang loai,
        @NotNull(message = "Nhập ngày bắt đầu.") LocalDate tuNgay,
        LocalDate denNgay,
        @NotBlank(message = "Nhập địa chỉ (nơi tạm trú / nơi đến).") @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự.") String diaChi,
        @NotBlank(message = "Nhập lý do.") @Size(max = 255, message = "Lý do tối đa 255 ký tự.") String lyDo) {
}
