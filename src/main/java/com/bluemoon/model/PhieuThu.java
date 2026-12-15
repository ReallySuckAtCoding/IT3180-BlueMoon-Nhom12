package com.bluemoon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Phiếu thu (MH-07). Số phiếu PT-yyyyMM-xxxxx sinh từ id sau khi lưu nên không trùng khi nhiều người thu cùng lúc.
 * Không có API sửa/xóa (QD-12); xem/in lại giữ nguyên số phiếu và số tiền (AC-014C, AC-017C).
 */
@Entity
@Table(name = "phieu_thu")
@Getter
@Setter
@NoArgsConstructor
public class PhieuThu extends BaseEntity {
    @Column(name = "so_phieu", unique = true, length = 30)
    private String soPhieu;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false, length = 10)
    private LoaiPhieuThu loai;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giao_dich_thu_phi_id", unique = true)
    private GiaoDichThuPhi giaoDichThuPhi;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "giao_dich_dong_gop_id", unique = true)
    private GiaoDichDongGop giaoDichDongGop;

    @Column(name = "tong_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal tongTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc", nullable = false, length = 15)
    private HinhThucThanhToan hinhThuc;

    @Column(name = "nguoi_nop", length = 100)
    private String nguoiNop;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;

    @Column(name = "nguoi_thu_id")
    private Long nguoiThuId;

    @Column(name = "thoi_diem_lap", nullable = false)
    private LocalDateTime thoiDiemLap;
}
