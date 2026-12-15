package com.bluemoon.model;

/** Quan hệ với chủ hộ (US-007/008). Mỗi hộ tại một ngày có tối đa một CHU_HO (AC-008B). */
public enum QuanHeChuHo {
    CHU_HO("Chủ hộ"), VO_CHONG("Vợ/chồng"), CON("Con"), CHA_ME("Cha/mẹ"), ANH_CHI_EM("Anh/chị/em"),
    ONG_BA("Ông/bà"), CHAU("Cháu"), KHAC("Khác");

    private final String ten;

    QuanHeChuHo(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
