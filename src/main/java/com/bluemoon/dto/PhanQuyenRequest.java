package com.bluemoon.dto;

import com.bluemoon.model.Quyen;
import com.bluemoon.model.VaiTro;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

/** Dùng cho duyệt tài khoản (AC-001C) và đổi vai trò/quyền (AC-005A). */
public record PhanQuyenRequest(
        @NotNull(message = "Chọn vai trò.") VaiTro vaiTro,
        Set<Quyen> danhSachQuyen) {
}
