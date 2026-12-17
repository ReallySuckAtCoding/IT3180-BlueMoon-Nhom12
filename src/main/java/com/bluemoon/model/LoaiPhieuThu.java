package com.bluemoon.model;

/** Phiếu thu dùng chung cho phí bắt buộc (US-015) và đóng góp tự nguyện (US-016). */
public enum LoaiPhieuThu {
    BAT_BUOC("Thu phí bắt buộc"), TU_NGUYEN("Đóng góp tự nguyện");

    private final String ten;

    LoaiPhieuThu(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
