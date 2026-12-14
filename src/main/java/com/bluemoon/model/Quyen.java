package com.bluemoon.model;

/**
 * Quyền nghiệp vụ Sprint 1–2 (bảng quyen). Quản trị có toàn bộ quyền;
 * Thành viên BQT được giao từng quyền khi duyệt hoặc phân quyền.
 * Sprint sau bổ sung quyền mới vào enum này và bảng quyen cùng lúc.
 */
public enum Quyen {
    HO_DAN_XEM("Xem hộ, căn hộ, nhân khẩu và cư trú"),
    HO_DAN_SUA("Tạo/sửa hộ, căn hộ, nhân khẩu và cư trú"),
    // Sprint 2 (US-011, US-012): khoản thu. Quyền ghi thu (THU_TIEN) để Sprint 3 khi có MH-05/06.
    KHOAN_THU_XEM("Xem biểu phí và đợt đóng góp"),
    KHOAN_THU_CAU_HINH("Cấu hình biểu phí và đợt đóng góp");

    private final String ten;

    Quyen(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
