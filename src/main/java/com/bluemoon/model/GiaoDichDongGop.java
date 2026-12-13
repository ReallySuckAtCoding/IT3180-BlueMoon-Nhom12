package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Giao dịch đóng góp tự nguyện. Sprint 2 chỉ tạo bảng để chặn xóa đợt đã có giao dịch (AC-012C);
 * API ghi nhận (MH-06, BM-US-016) thuộc Sprint 3.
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
}
