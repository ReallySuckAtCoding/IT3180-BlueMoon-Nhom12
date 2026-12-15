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
 * Giao dịch thu đủ một bảng kê (US-015, QD-10). UNIQUE bang_ke_id: CSDL cũng chặn lần thu thứ hai (AC-015D);
 * UNIQUE ma_thao_tac: gửi lặp cùng mã không tạo lần thu mới (AC-015C, BM-NFR-012).
 */
@Entity
@Table(name = "giao_dich_thu_phi")
@Getter
@Setter
@NoArgsConstructor
public class GiaoDichThuPhi extends BaseEntity {
    @Column(name = "ma_giao_dich", unique = true, length = 30)
    private String maGiaoDich;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bang_ke_id", nullable = false, unique = true)
    private BangKeThu bangKe;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    @Column(name = "so_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTien;

    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc", nullable = false, length = 15)
    private HinhThucThanhToan hinhThuc;

    @Column(name = "nguoi_nop", length = 100)
    private String nguoiNop;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;

    @Column(name = "ma_thao_tac", nullable = false, unique = true, length = 40)
    private String maThaoTac;

    @Column(name = "nguoi_thu_id")
    private Long nguoiThuId;

    @Column(name = "thoi_diem_thu", nullable = false)
    private LocalDateTime thoiDiemThu;
}
