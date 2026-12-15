package com.bluemoon.model;

/**
 * Quyền nghiệp vụ Sprint 1–3 (bảng quyen). Quản trị có toàn bộ quyền;
 * Thành viên BQT được giao từng quyền khi duyệt hoặc phân quyền.
 * Sprint sau bổ sung quyền mới vào enum này và bảng quyen cùng lúc.
 */
public enum Quyen {
    HO_DAN_XEM("Xem hộ, căn hộ, nhân khẩu và cư trú"),
    HO_DAN_SUA("Tạo/sửa hộ, căn hộ, nhân khẩu và cư trú"),
    // Sprint 2 (US-011, US-012): khoản thu. Sprint 3 mở rộng phạm vi: XEM gồm kỳ thu, bảng kê, phiếu thu;
    // CAU_HINH gồm lập dự thảo và phát hành kỳ thu (MH-03/04).
    KHOAN_THU_XEM("Xem biểu phí, đợt đóng góp, kỳ thu, bảng kê và phiếu thu"),
    KHOAN_THU_CAU_HINH("Cấu hình biểu phí, đợt đóng góp; lập và phát hành kỳ thu"),
    // Sprint 3 (US-015, US-016, AC-005B): ghi nhận thu phí bắt buộc, đóng góp tự nguyện và in phiếu thu (MH-05/06/07).
    THU_TIEN("Ghi nhận thu phí, đóng góp và in phiếu thu");

    private final String ten;

    Quyen(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
