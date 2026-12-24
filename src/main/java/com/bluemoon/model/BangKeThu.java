package com.bluemoon.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Bảng kê thu phí bắt buộc của một hộ trong một kỳ (tháng). Một hộ chỉ có một bảng kê mỗi kỳ (AC-013C, UNIQUE ho_dan_id + ky).
 * Mã bảng kê BK-yyyyMM-&lt;mã hộ&gt; chỉ sinh khi phát hành (AC-014A). Bảng kê đã phát hành không bị tính lại (QD-08).
 */
@Entity
@Table(name = "bang_ke_thu", uniqueConstraints = {
        @UniqueConstraint(name = "uq_bang_ke_thu_ho_ky", columnNames = {"ho_dan_id", "ky"}),
        // LG-22 (Sprint 5): một căn chỉ có một thông báo phí mỗi kỳ, kể cả khi dữ liệu cư trú cũ bị chồng lấn
        @UniqueConstraint(name = "uq_bang_ke_thu_can_ky", columnNames = {"can_ho_id", "ky"})})
@Getter
@Setter
@NoArgsConstructor
public class BangKeThu extends BaseEntity {
    @Column(name = "ma_bang_ke", unique = true, length = 40)
    private String maBangKe;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    /** LG-22 (Sprint 5): căn hộ của bảng kê, chụp lại lúc lập để CSDL chặn hai bảng kê cùng căn cùng kỳ. */
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "can_ho_id", nullable = false)
    private CanHo canHo;

    /** Ngày 1 của tháng tính phí. */
    @Column(name = "ky", nullable = false)
    private LocalDate ky;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 15)
    private TrangThaiBangKe trangThai = TrangThaiBangKe.DU_THAO;

    /** Bản chụp diện tích tính phí tại ngày 1 của kỳ (null nếu chỉ có phí theo hộ). */
    @Column(name = "dien_tich", precision = 8, scale = 2)
    private BigDecimal dienTich;

    @Column(name = "tong_tien", nullable = false, precision = 14, scale = 0)
    private BigDecimal tongTien = BigDecimal.ZERO;

    @Column(name = "han_nop")
    private LocalDate hanNop;

    @Column(name = "thoi_diem_phat_hanh")
    private LocalDateTime thoiDiemPhatHanh;

    @Column(name = "nguoi_lap_id")
    private Long nguoiLapId;

    @Column(name = "nguoi_phat_hanh_id")
    private Long nguoiPhatHanhId;

    @OneToMany(mappedBy = "bangKe", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DongPhaiThu> dong = new ArrayList<>();
}
