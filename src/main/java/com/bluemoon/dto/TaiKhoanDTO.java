package com.bluemoon.dto;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.Quyen;
import com.bluemoon.model.TrangThaiTaiKhoan;
import com.bluemoon.model.VaiTro;

import java.time.LocalDateTime;
import java.util.List;

/** Thông tin tài khoản trả về; không bao giờ chứa mật khẩu hoặc giá trị băm. */
public record TaiKhoanDTO(
        Long id,
        String tenDangNhap,
        String hoTen,
        String soDienThoai,
        String email,
        VaiTro vaiTro,
        String tenVaiTro,
        TrangThaiTaiKhoan trangThai,
        String tenTrangThai,
        List<Quyen> danhSachQuyen,
        Long nguoiDuyetId,
        LocalDateTime thoiDiemDuyet,
        String lyDoTuChoi,
        LocalDateTime ngayTao) {

    public static TaiKhoanDTO tu(NguoiDung n) {
        return new TaiKhoanDTO(n.getId(), n.getTenDangNhap(), n.getHoTen(), n.getSoDienThoai(), n.getEmail(),
                n.getVaiTro(), n.getVaiTro() == null ? null : n.getVaiTro().getTen(),
                n.getTrangThai(), n.getTrangThai().getTen(),
                n.quyenHieuLuc().stream().sorted().toList(),
                n.getNguoiDuyetId(), n.getThoiDiemDuyet(), n.getLyDoTuChoi(), n.getCreatedAt());
    }
}
