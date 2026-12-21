package com.bluemoon.service.thongke;

import com.bluemoon.exception.LoiNghiepVu;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * Sprint 4 (Part-03, QD-13, QD-14, dự thảo D23): đọc tham số kỳ và thời điểm chốt T dùng chung cho thống kê/tra cứu/báo cáo.
 * ngayChot = D nghĩa là chốt đến hết ngày D (23:59:59); không truyền = thời điểm hiện tại.
 * Giờ hệ thống phải là Asia/Ho_Chi_Minh (QD-07): bản desktop đặt -Duser.timezone, bản web ghi trong README.
 */
public final class MocChot {
    private MocChot() {
    }

    public static LocalDateTime chot(String ngayChot) {
        if (ngayChot == null || ngayChot.isBlank()) return LocalDateTime.now();
        try {
            return LocalDate.parse(ngayChot.trim()).atTime(LocalTime.of(23, 59, 59));
        } catch (DateTimeParseException ex) {
            throw LoiNghiepVu.duLieuSai("ngayChot", "Ngày chốt phải có dạng yyyy-MM-dd.");
        }
    }

    public static YearMonth thang(String thang, boolean batBuoc) {
        if (thang == null || thang.isBlank()) {
            if (batBuoc) throw LoiNghiepVu.duLieuSai("thang", "Vui lòng chọn kỳ (tháng) cần thống kê.");
            return null;
        }
        try {
            return YearMonth.parse(thang.trim());
        } catch (DateTimeParseException ex) {
            throw LoiNghiepVu.duLieuSai("thang", "Kỳ phải có dạng yyyy-MM.");
        }
    }

    public static LocalDate ngay(String truong, String giaTri) {
        if (giaTri == null || giaTri.isBlank()) return null;
        try {
            return LocalDate.parse(giaTri.trim());
        } catch (DateTimeParseException ex) {
            throw LoiNghiepVu.duLieuSai(truong, "Ngày phải có dạng yyyy-MM-dd.");
        }
    }
}
