package com.bluemoon.model;

/** Biến động nhân khẩu (US-008). GHI_NHAN_BAN_DAU sinh tự động khi thêm nhân khẩu (US-007). */
public enum LoaiBienDong {
    GHI_NHAN_BAN_DAU("Ghi nhận ban đầu"), CHUYEN_DEN("Chuyển đến"), CHUYEN_DI("Chuyển đi"), DOI_QUAN_HE("Đổi quan hệ");

    private final String ten;

    LoaiBienDong(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
