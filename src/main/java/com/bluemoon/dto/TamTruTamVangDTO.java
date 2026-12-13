package com.bluemoon.dto;

import com.bluemoon.model.LoaiTamTruTamVang;
import com.bluemoon.model.TamTruTamVang;

import java.time.LocalDate;

/** trangThai tính theo ngày hôm nay: SAP_HIEU_LUC / DANG_HIEU_LUC / DA_KET_THUC (AC-009A, AC-009C). */
public record TamTruTamVangDTO(Long id, Long nhanKhauId, String maNhanKhau, String hoTen, Long hoDanId, String maHo,
                               LoaiTamTruTamVang loai, LocalDate tuNgay, LocalDate denNgay, String diaChi,
                               String lyDo, String trangThai) {

    public static TamTruTamVangDTO tu(TamTruTamVang t, LocalDate homNay) {
        String tt = t.getTuNgay().isAfter(homNay) ? "SAP_HIEU_LUC"
                : t.hieuLucTai(homNay) ? "DANG_HIEU_LUC" : "DA_KET_THUC";
        return new TamTruTamVangDTO(t.getId(), t.getNhanKhau().getId(), t.getNhanKhau().getMaNhanKhau(),
                t.getNhanKhau().getHoTen(), t.getHoDan().getId(), t.getHoDan().getMaHo(), t.getLoai(),
                t.getTuNgay(), t.getDenNgay(), t.getDiaChi(), t.getLyDo(), tt);
    }
}
