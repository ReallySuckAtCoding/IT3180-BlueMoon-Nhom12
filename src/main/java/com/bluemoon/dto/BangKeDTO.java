package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Bảng kê một hộ một kỳ (MH-03 dòng, MH-04 thông báo, MH-05 thu tiền).
 * trangThaiHienThi: DU_THAO / CHUA_NOP / QUA_HAN (hôm nay sau hạn nộp, QD-14) / DA_NOP.
 */
public record BangKeDTO(Long id, String maBangKe, String thang, LocalDate ky, String trangThai, String trangThaiHienThi,
                        Long hoDanId, String maHo, String maCanHo, String tenChuHo, BigDecimal dienTich,
                        BigDecimal tongTien, BigDecimal daThu, BigDecimal conThieu, LocalDate hanNop,
                        LocalDateTime thoiDiemPhatHanh, String soPhieu, List<Dong> dong) {

    public record Dong(Long id, Long loaiPhiId, String maLoaiPhi, String tenLoaiPhi, String cachTinh, Long bieuPhiId,
                       BigDecimal dienTich, BigDecimal donGia, BigDecimal soTienChuaLamTron, BigDecimal soTien,
                       BigDecimal daThu, BigDecimal conThieu, String congThuc) {
    }
}
