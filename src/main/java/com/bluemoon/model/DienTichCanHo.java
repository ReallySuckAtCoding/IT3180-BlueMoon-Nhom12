package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Một phiên bản diện tích tính phí, hiệu lực trong khoảng [tuNgay, denNgay) theo QD-07. */
@Entity
@Table(name = "dien_tich_can_ho")
@Getter
@Setter
@NoArgsConstructor
public class DienTichCanHo extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "can_ho_id", nullable = false)
    private CanHo canHo;

    @Column(name = "dien_tich", nullable = false, precision = 8, scale = 2)
    private BigDecimal dienTich;

    @Column(name = "tu_ngay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "den_ngay")
    private LocalDate denNgay;

    @Column(name = "nguoi_ghi_id")
    private Long nguoiGhiId;

    public boolean hieuLucTai(LocalDate ngay) {
        return !tuNgay.isAfter(ngay) && (denNgay == null || denNgay.isAfter(ngay));
    }
}
