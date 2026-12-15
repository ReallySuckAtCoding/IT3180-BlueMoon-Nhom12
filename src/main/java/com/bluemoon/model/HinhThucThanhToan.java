package com.bluemoon.model;

/** Hình thức nộp tiền BQT đã kiểm tra (QD-10): chưa tích hợp ngân hàng/cổng thanh toán. */
public enum HinhThucThanhToan {
    TIEN_MAT("Tiền mặt"), CHUYEN_KHOAN("Chuyển khoản");

    private final String ten;

    HinhThucThanhToan(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
