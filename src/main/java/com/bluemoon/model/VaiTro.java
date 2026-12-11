package com.bluemoon.model;

/** Vai trò theo Ma_tran_quyen (07_User_Story): Quản trị và Thành viên BQT. Cư dân không có tài khoản ở v1.0. */
public enum VaiTro {
    QUAN_TRI("Quản trị"),
    THANH_VIEN_BQT("Thành viên BQT");

    private final String ten;

    VaiTro(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
