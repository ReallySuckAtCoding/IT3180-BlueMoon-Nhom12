package com.bluemoon.model;

/**
 * Trạng thái bảng kê thu phí tháng của một hộ (BM-US-013…015, dự thảo D14).
 * DU_THAO: còn tính lại được; DA_PHAT_HANH: số tiền cố định, chờ thu; DA_NOP: đã thu đủ một lần (QD-10).
 * Không có trạng thái "nộp một phần" trong v1.0.
 */
public enum TrangThaiBangKe {
    DU_THAO("Dự thảo"), DA_PHAT_HANH("Đã phát hành"), DA_NOP("Đã nộp");

    private final String ten;

    TrangThaiBangKe(String ten) { this.ten = ten; }

    public String getTen() { return ten; }
}
