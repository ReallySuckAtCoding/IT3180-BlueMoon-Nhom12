package com.bluemoon.dto;

import com.bluemoon.model.TrangThaiDotDongGop;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Đợt đóng góp. laTuNguyen luôn true; không có khoản nợ nào gắn với đợt (AC-012B).
 * trangThaiHienThi: CHUA_BAT_DAU / DANG_MO / QUA_HAN (đã qua ngày kết thúc, chưa bấm kết thúc) / DA_KET_THUC.
 * tongDaNhan, soHoThamGia đọc từ giao dịch (Sprint 3 mới có API ghi nhận nên hiện thường = 0).
 */
public record DotDongGopDTO(Long id, String maDot, String ten, String mucDich, LocalDate tuNgay, LocalDate denNgay,
                            TrangThaiDotDongGop trangThai, String trangThaiHienThi, LocalDate ngayKetThucThucTe,
                            boolean laTuNguyen, boolean nhanDongGop, long soGiaoDich, long soHoThamGia,
                            BigDecimal tongDaNhan, boolean duocXoa, BigDecimal mucTieu) {
}
