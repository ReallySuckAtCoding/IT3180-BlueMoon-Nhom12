package com.bluemoon.dto;

import com.bluemoon.model.GioiTinh;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

/** Sửa hồ sơ nhân khẩu; không đổi hộ/quan hệ ở đây (dùng biến động US-008) để không mất lịch sử (AC-007C). */
public record CapNhatNhanKhauRequest(
        @NotBlank(message = "Nhập họ tên.") @Size(max = 100, message = "Họ tên tối đa 100 ký tự.") String hoTen,
        @NotNull(message = "Nhập ngày sinh.") LocalDate ngaySinh,
        @NotNull(message = "Chọn giới tính.") GioiTinh gioiTinh,
        @Pattern(regexp = "^$|^[0-9]{12}$", message = "Số định danh (CCCD) gồm 12 chữ số; để trống nếu chưa có.")
        String soDinhDanh,
        @Size(max = 100, message = "Nghề nghiệp tối đa 100 ký tự.") String ngheNghiep,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu) {
}
