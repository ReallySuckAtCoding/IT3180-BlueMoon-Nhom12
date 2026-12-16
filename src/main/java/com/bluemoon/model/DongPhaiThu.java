package com.bluemoon.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Một dòng phải thu của bảng kê: một loại phí. Lưu bản chụp diện tích, đơn giá, biểu phí áp dụng tại ngày 1 của kỳ (AC-014A)
 * để kỳ đã phát hành tra lại vẫn ra đúng số cũ dù biểu phí/diện tích đổi sau đó (AC-011C, AC-013C).
 * soTien = làm tròn HALF_UP về đồng của soTienChuaLamTron (QD-09, AC-013D).
 */
@Entity
@Table(name = "dong_phai_thu", uniqueConstraints = @UniqueConstraint(name = "uq_dong_phai_thu_bang_ke_loai", columnNames = {"bang_ke_id", "loai_phi_id"}))
@Getter
@Setter
@NoArgsConstructor
public class DongPhaiThu extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bang_ke_id", nullable = false)
    private BangKeThu bangKe;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "loai_phi_id", nullable = false)
    private LoaiPhi loaiPhi;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bieu_phi_id", nullable = false)
    private BieuPhi bieuPhi;

    @Column(name = "dien_tich", precision = 8, scale = 2)
    private BigDecimal dienTich;

    @Column(name = "don_gia", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGia;

    @Column(name = "so_tien_chua_lam_tron", nullable = false, precision = 18, scale = 4)
    private BigDecimal soTienChuaLamTron;

    @Column(name = "so_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTien;
}
