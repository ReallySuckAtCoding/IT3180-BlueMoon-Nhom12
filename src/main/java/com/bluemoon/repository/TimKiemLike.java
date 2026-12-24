package com.bluemoon.repository;

/**
 * Sprint 5 – LG-16, LG-25: thoát ký tự đại diện của LIKE để từ khóa "%" hoặc "_" được tìm đúng nghĩa đen.
 * Dùng ký tự thoát '!' (không dùng '\' vì MySQL coi '\' trong chuỗi là ký tự thoát của chính chuỗi).
 * Câu truy vấn dùng: {@code like lower(concat('%', :tuKhoa, '%')) escape '!'}.
 */
public final class TimKiemLike {
    public static final char KY_TU_THOAT = '!';

    private TimKiemLike() {
    }

    /** null/rỗng → null (không lọc); còn lại: cắt khoảng trắng và thoát !, %, _. */
    public static String thoat(String tuKhoa) {
        if (tuKhoa == null || tuKhoa.isBlank()) return null;
        String s = tuKhoa.trim();
        StringBuilder b = new StringBuilder(s.length() + 4);
        for (char ch : s.toCharArray()) {
            if (ch == KY_TU_THOAT || ch == '%' || ch == '_') b.append(KY_TU_THOAT);
            b.append(ch);
        }
        return b.toString();
    }
}
