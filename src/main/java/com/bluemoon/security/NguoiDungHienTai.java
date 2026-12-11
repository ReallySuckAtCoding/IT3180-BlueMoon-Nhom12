package com.bluemoon.security;

import com.bluemoon.model.Quyen;
import com.bluemoon.model.VaiTro;

import java.util.Set;

/** Thông tin người dùng đã xác thực, đặt vào SecurityContext cho mỗi request. */
public record NguoiDungHienTai(Long id, String tenDangNhap, VaiTro vaiTro, Set<Quyen> quyen) {
}
