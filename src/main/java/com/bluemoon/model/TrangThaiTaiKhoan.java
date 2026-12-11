package com.bluemoon.model;

public enum TrangThaiTaiKhoan {
    CHO_DUYET("Chờ duyệt"),
    HOAT_DONG("Hoạt động"),
    TU_CHOI("Từ chối"),
    KHOA("Bị khóa");

    private final String ten;

    TrangThaiTaiKhoan(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
