package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Sổ biến động nhân khẩu (US-008): chỉ thêm, không sửa/xóa, để tái hiện lịch sử. */
@Entity
@Table(name = "bien_dong_nhan_khau")
@Getter
@Setter
@NoArgsConstructor
public class BienDongNhanKhau extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "nhan_khau_id", nullable = false)
    private NhanKhau nhanKhau;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false, length = 20)
    private LoaiBienDong loai;

    @Column(name = "ngay_hieu_luc", nullable = false)
    private LocalDate ngayHieuLuc;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ho_cu_id")
    private HoDan hoCu;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ho_moi_id")
    private HoDan hoMoi;

    @Enumerated(EnumType.STRING)
    @Column(name = "quan_he_cu", length = 20)
    private QuanHeChuHo quanHeCu;

    @Enumerated(EnumType.STRING)
    @Column(name = "quan_he_moi", length = 20)
    private QuanHeChuHo quanHeMoi;

    @Column(name = "ly_do", length = 255)
    private String lyDo;

    @Column(name = "nguoi_ghi_id")
    private Long nguoiGhiId;
}
