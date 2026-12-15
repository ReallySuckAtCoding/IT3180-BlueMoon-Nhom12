package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phiếu thu (MH-07). daGhiTruoc = true khi yêu cầu gửi lặp cùng mã thao tác: trả lại phiếu cũ, không ghi mới (AC-015C, AC-016C).
 * nguon: mã bảng kê (bắt buộc) hoặc mã đợt (tự nguyện).
 */
public record PhieuThuDTO(Long id, String soPhieu, String loai, String tenLoai, String maGiaoDich, String maThaoTac,
                          LocalDateTime thoiDiemLap, Long hoDanId, String maHo, String maCanHo, String tenChuHo,
                          String nguoiNop, String hinhThuc, String tenHinhThuc, String ghiChu, Long nguoiThuId,
                          String tenNguoiThu, BigDecimal tongTien, String tongTienBangChu, String nguon, String tenNguon,
                          List<Dong> chiTiet, boolean daGhiTruoc) {

    public record Dong(String noiDung, BigDecimal soTien) {
    }

    public PhieuThuDTO danhDauGhiTruoc() {
        return new PhieuThuDTO(id, soPhieu, loai, tenLoai, maGiaoDich, maThaoTac, thoiDiemLap, hoDanId, maHo, maCanHo, tenChuHo,
                nguoiNop, hinhThuc, tenHinhThuc, ghiChu, nguoiThuId, tenNguoiThu, tongTien, tongTienBangChu, nguon, tenNguon,
                chiTiet, true);
    }
}
