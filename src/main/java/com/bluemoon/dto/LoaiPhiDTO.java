package com.bluemoon.dto;

import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.LoaiPhi;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Loại phí kèm phiên bản đang áp dụng tại ngày xem (null nếu chưa cấu hình). */
public record LoaiPhiDTO(Long id, String ma, String ten, CachTinhPhi cachTinh, String moTa,
                         Long bieuPhiApDungId, BigDecimal donGiaApDung, LocalDate apDungTuNgay, LocalDate apDungDenNgay) {

    public static LoaiPhiDTO tu(LoaiPhi l, BieuPhiDTO apDung) {
        return new LoaiPhiDTO(l.getId(), l.getMa(), l.getTen(), l.getCachTinh(), l.getMoTa(),
                apDung == null ? null : apDung.id(), apDung == null ? null : apDung.donGia(),
                apDung == null ? null : apDung.tuNgay(), apDung == null ? null : apDung.denNgay());
    }
}
