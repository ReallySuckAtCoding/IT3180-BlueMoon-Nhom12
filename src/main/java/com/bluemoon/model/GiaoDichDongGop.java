package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Giao dịch đóng góp tự nguyện (BM-US-016, MH-06). Sprint 2 tạo bảng để chặn xóa đợt đã có giao dịch (AC-012C);
 * Sprint 3 thêm API ghi nhận, hình thức thanh toán, người nộp, ghi chú. Một hộ được đóng nhiều lần (QD-11).
 */
@Entity
@Table(name = "giao_dich_dong_gop")
@Getter
@Setter
@NoArgsConstructor
public class GiaoDichDongGop extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dot_dong_gop_id", nullable = false)
    private DotDongGop dotDongGop;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    @Column(name = "so_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal soTien;

    @Column(name = "thoi_diem_nop", nullable = false)
    private LocalDateTime thoiDiemNop;

    @Column(name = "ma_thao_tac", nullable = false, unique = true, length = 40)
    private String maThaoTac;

    @Column(name = "nguoi_thu_id")
    private Long nguoiThuId;

    @Enumerated(EnumType.STRING)
    @Column(name = "hinh_thuc", nullable = false, length = 15)
    private HinhThucThanhToan hinhThuc = HinhThucThanhToan.TIEN_MAT;

    @Column(name = "nguoi_nop", length = 100)
    private String nguoiNop;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;
}
