package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Xem trước số tiền một tháng: diện tích × đơn giá, làm tròn HALF_UP về đồng (QD-09). */
public record XemTruocPhiDTO(Long loaiPhiId, String tenLoaiPhi, LocalDate ngay, Long bieuPhiId, BigDecimal donGia,
                             BigDecimal dienTich, BigDecimal soTien, String congThuc) {
}
