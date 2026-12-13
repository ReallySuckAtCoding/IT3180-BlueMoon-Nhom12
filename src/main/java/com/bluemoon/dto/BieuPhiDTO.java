package com.bluemoon.dto;

import com.bluemoon.model.BieuPhi;
import com.bluemoon.model.CachTinhPhi;

import java.math.BigDecimal;
import java.time.LocalDate;

/** trangThai theo ngày xem: DANG_AP_DUNG / SAP_AP_DUNG / HET_HIEU_LUC. Phiên bản đã lưu chỉ xem, không sửa giá. */
public record BieuPhiDTO(Long id, Long loaiPhiId, String maLoaiPhi, String tenLoaiPhi, CachTinhPhi cachTinh,
                         BigDecimal donGia, LocalDate tuNgay, LocalDate denNgay, String ghiChu, String trangThai) {

    public static BieuPhiDTO tu(BieuPhi b, LocalDate ngay) {
        String tt = b.getTuNgay().isAfter(ngay) ? "SAP_AP_DUNG" : b.hieuLucTai(ngay) ? "DANG_AP_DUNG" : "HET_HIEU_LUC";
        return new BieuPhiDTO(b.getId(), b.getLoaiPhi().getId(), b.getLoaiPhi().getMa(), b.getLoaiPhi().getTen(),
                b.getLoaiPhi().getCachTinh(), b.getDonGia(), b.getTuNgay(), b.getDenNgay(), b.getGhiChu(), tt);
    }
}
