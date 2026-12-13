package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Một phiên bản biểu phí, hiệu lực [tuNgay, denNgay). Không sửa đơn giá của phiên bản đã lưu:
 * đổi giá = tạo phiên bản mới (AC-011C). Tiền dùng DECIMAL (QD-09).
 */
@Entity
@Table(name = "bieu_phi")
@Getter
@Setter
@NoArgsConstructor
public class BieuPhi extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "loai_phi_id", nullable = false)
    private LoaiPhi loaiPhi;

    @Column(name = "don_gia", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGia;

    @Column(name = "tu_ngay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "den_ngay")
    private LocalDate denNgay;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;

    @Column(name = "nguoi_tao_id")
    private Long nguoiTaoId;

    public boolean hieuLucTai(LocalDate ngay) {
        return !tuNgay.isAfter(ngay) && (denNgay == null || denNgay.isAfter(ngay));
    }
}
