package com.bluemoon.model;

public enum GioiTinh {
    NAM("Nam"), NU("Nữ"), KHAC("Khác");

    private final String ten;

    GioiTinh(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
