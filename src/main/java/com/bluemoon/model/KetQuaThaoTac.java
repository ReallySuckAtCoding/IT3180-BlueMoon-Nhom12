package com.bluemoon.model;

/** Sprint 5 – audit log: kết quả của một thao tác được ghi vết. */
public enum KetQuaThaoTac {
    THANH_CONG("Thành công"),
    THAT_BAI("Thất bại"),
    TU_CHOI("Bị từ chối (không có quyền)");

    private final String ten;

    KetQuaThaoTac(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
