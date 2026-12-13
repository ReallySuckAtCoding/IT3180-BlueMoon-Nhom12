package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Hồ sơ nhân khẩu (BM-US-007, QD-06). Liên kết với hộ nằm ở bảng cu_tru theo khoảng hiệu lực (QD-07),
 * nên sửa hồ sơ không làm mất lịch sử cư trú (AC-007C). Định danh giấy tờ tùy chọn nhưng không trùng.
 */
@Entity
@Table(name = "nhan_khau")
@Getter
@Setter
@NoArgsConstructor
public class NhanKhau extends BaseEntity {

    @Column(name = "ma_nhan_khau", unique = true, length = 20)
    private String maNhanKhau;

    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "ngay_sinh", nullable = false)
    private LocalDate ngaySinh;

    @Enumerated(EnumType.STRING)
    @Column(name = "gioi_tinh", nullable = false, length = 10)
    private GioiTinh gioiTinh;

    @Column(name = "so_dinh_danh", unique = true, length = 12)
    private String soDinhDanh;

    @Column(name = "nghe_nghiep", length = 100)
    private String ngheNghiep;

    @Column(name = "ngay_ghi_nhan", nullable = false)
    private LocalDate ngayGhiNhan;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;
}
