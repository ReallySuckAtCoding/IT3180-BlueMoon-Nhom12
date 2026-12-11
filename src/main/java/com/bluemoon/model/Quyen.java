package com.bluemoon.model;

/**
 * Quyền nghiệp vụ Sprint 1 (bảng quyen). Quản trị có toàn bộ quyền;
 * Thành viên BQT được giao từng quyền khi duyệt hoặc phân quyền.
 * Sprint sau bổ sung quyền mới vào enum này và bảng quyen cùng lúc.
 */
public enum Quyen {
    HO_DAN_XEM("Xem hộ và căn hộ"),
    HO_DAN_SUA("Tạo/sửa hộ và căn hộ");

    private final String ten;

    Quyen(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
