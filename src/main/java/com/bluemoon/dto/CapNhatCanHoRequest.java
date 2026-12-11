package com.bluemoon.dto;

import jakarta.validation.constraints.*;

/** Sửa thông tin mô tả căn hộ; mã căn không đổi, diện tích đổi qua API riêng có ngày hiệu lực. */
public record CapNhatCanHoRequest(
        @NotBlank(message = "Nhập tòa nhà.") @Size(max = 20, message = "Tòa nhà tối đa 20 ký tự.") String toaNha,
        @NotNull(message = "Nhập tầng.") @Min(value = 1, message = "Tầng từ 1 đến 100.") @Max(value = 100, message = "Tầng từ 1 đến 100.") Integer tang,
        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự.") String ghiChu) {
}
