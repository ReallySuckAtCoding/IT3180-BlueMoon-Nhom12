package com.bluemoon.model;

public enum LoaiTamTruTamVang {
    TAM_TRU("Tạm trú"), TAM_VANG("Tạm vắng");

    private final String ten;

    LoaiTamTruTamVang(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
