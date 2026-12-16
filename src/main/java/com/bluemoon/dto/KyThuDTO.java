package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Kỳ thu tháng (MH-03/04). trangThaiKy: CHUA_LAP / DU_THAO / PHAT_HANH_MOT_PHAN / DA_PHAT_HANH.
 * bangKe: các bảng kê đã lập (Tab hộ hợp lệ); hoLoi: hộ thiếu diện tích/đơn giá, không có bảng kê (Tab lỗi, AC-013B).
 */
public record KyThuDTO(String thang, LocalDate dauKy, String trangThaiKy, int soHoHieuLuc, int soDuThao, int soDaPhatHanh,
                       int soDaNop, BigDecimal tongDuThao, BigDecimal tongDaPhatHanh, List<BangKeDTO> bangKe,
                       List<HoLoi> hoLoi, String thongBao) {

    public record HoLoi(Long hoDanId, String maHo, String maCanHo, String tenChuHo, List<String> lyDo) {
    }
}
