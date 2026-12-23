package com.bluemoon.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sprint 5 – LG-12: định dạng ngày hiển thị cho người dùng (dd/MM/yyyy) trong thông báo lỗi và thông báo nghiệp vụ.
 * API JSON vẫn trả ngày ISO yyyy-MM-dd ở các trường dữ liệu; chỉ câu chữ cho người đọc mới dùng định dạng Việt Nam.
 */
public final class DinhDang {
    public static final DateTimeFormatter NGAY = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter NGAY_GIO = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private DinhDang() {
    }

    public static String ngay(LocalDate d) {
        return d == null ? "—" : d.format(NGAY);
    }

    public static String ngayGio(LocalDateTime t) {
        return t == null ? "—" : t.format(NGAY_GIO);
    }
}
