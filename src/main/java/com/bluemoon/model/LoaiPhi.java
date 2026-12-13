package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Loại phí bắt buộc (US-011). Sprint 2 có 2 loại độc lập theo MH-01: Phí dịch vụ, Phí quản lý. */
@Entity
@Table(name = "loai_phi")
@Getter
@Setter
@NoArgsConstructor
public class LoaiPhi extends BaseEntity {

    @Column(name = "ma", nullable = false, unique = true, length = 30)
    private String ma;

    @Column(name = "ten", nullable = false, length = 100)
    private String ten;

    @Enumerated(EnumType.STRING)
    @Column(name = "cach_tinh", nullable = false, length = 10)
    private CachTinhPhi cachTinh;

    @Column(name = "mo_ta", length = 255)
    private String moTa;
}
