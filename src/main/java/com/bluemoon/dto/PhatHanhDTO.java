package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Kết quả phát hành: số thông báo đã phát hành, tổng tiền, hộ bị chặn vì lỗi dữ liệu (AC-014B). */
public record PhatHanhDTO(String thang, LocalDate hanNop, int soPhatHanh, BigDecimal tongTien, List<String> maBangKe,
                          List<KyThuDTO.HoLoi> hoBiChan, String thongBao) {
}
