package com.bluemoon.model;

/** Cách tính phí bắt buộc: theo m² diện tích tính phí hoặc cố định theo hộ (US-011). */
public enum CachTinhPhi {
    THEO_M2("Theo m²/tháng"), THEO_HO("Theo hộ/tháng");

    private final String ten;

    CachTinhPhi(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
