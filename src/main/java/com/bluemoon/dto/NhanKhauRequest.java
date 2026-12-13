package com.bluemoon.dto;

import com.bluemoon.model.GioiTinh;
import com.bluemoon.model.QuanHeChuHo;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Thêm nhân khẩu gắn hộ (AC-007A). CCCD tùy chọn, 12 chữ số, không trùng (QD-06, AC-007B). */
public record NhanKhauRequest(
        @NotBlank(message = "Nhập họ tên.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.") String hoTen,
        @NotNull(message = "Nhập ngày sinh.") LocalDate ngaySinh,
        @NotNull(message = "Chọn giới tính.") GioiTinh gioiTinh,
        @Pattern(regexp = "^$|^[0-9]{12}$", message = "Số định danh (CCCD) gồm 12 chữ số; để trống nếu chưa có.")
        String soDinhDanh,
        @Size(max = 100, message = "Nghề nghiệp tối đa 100 ký tự.") String ngheNghiep,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu,
        @NotNull(message = "Chọn hộ.") Long hoDanId,
        @NotNull(message = "Chọn quan hệ với chủ hộ.") QuanHeChuHo quanHe,
        @NotNull(message = "Nhập ngày ghi nhận.") LocalDate ngayGhiNhan) {
}
