package com.bluemoon.model;

public enum TrangThaiDotDongGop {
    DANG_MO("Đang mở"), DA_KET_THUC("Đã kết thúc");

    private final String ten;

    TrangThaiDotDongGop(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
