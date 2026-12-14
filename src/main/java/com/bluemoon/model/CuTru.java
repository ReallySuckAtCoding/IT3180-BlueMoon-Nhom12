package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Quan hệ cư trú người–hộ trong khoảng [tuNgay, denNgay); denNgay null = còn hiệu lực (QD-07, US-008). */
@Entity
@Table(name = "cu_tru")
@Getter
@Setter
@NoArgsConstructor
public class CuTru extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "nhan_khau_id", nullable = false)
    private NhanKhau nhanKhau;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    @Enumerated(EnumType.STRING)
    @Column(name = "quan_he", nullable = false, length = 20)
    private QuanHeChuHo quanHe;

    @Column(name = "tu_ngay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "den_ngay")
    private LocalDate denNgay;

    public boolean hieuLucTai(LocalDate ngay) {
        return !tuNgay.isAfter(ngay) && (denNgay == null || denNgay.isAfter(ngay));
    }
}
