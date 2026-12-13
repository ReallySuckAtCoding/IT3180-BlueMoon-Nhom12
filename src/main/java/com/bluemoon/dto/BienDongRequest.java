package com.bluemoon.dto;

import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.QuanHeChuHo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * Ghi biến động (US-008): CHUYEN_DI (đóng cư trú tại D), CHUYEN_DEN (mở cư trú ở hoDanMoiId từ D, cần quanHeMoi),
 * DOI_QUAN_HE (đóng tại D, mở lại cùng hộ với quanHeMoi).
 */
public record BienDongRequest(
        @NotNull(message = "Chọn nhân khẩu.") Long nhanKhauId,
        @NotNull(message = "Chọn loại biến động.") LoaiBienDong loai,
        @NotNull(message = "Nhập ngày hiệu lực.") LocalDate ngayHieuLuc,
        Long hoDanMoiId,
        QuanHeChuHo quanHeMoi,
        @NotBlank(message = "Nhập lý do.") @Size(max = 255, message = "Lý do tối đa 255 ký tự.") String lyDo) {
}
