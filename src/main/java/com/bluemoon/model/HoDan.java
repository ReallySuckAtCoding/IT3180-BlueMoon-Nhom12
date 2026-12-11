package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "ho_dan")
@Getter
@Setter
@NoArgsConstructor
public class HoDan extends BaseEntity {

    @Column(name = "ma_ho", nullable = false, unique = true, length = 20)
    private String maHo;

    @Column(name = "ten_chu_ho", nullable = false, length = 100)
    private String tenChuHo;

    @Column(name = "so_dien_thoai", length = 15)
    private String soDienThoai;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "can_ho_id", nullable = false)
    private CanHo canHo;

    @Column(name = "ngay_bat_dau", nullable = false)
    private LocalDate ngayBatDau;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiHieuLuc trangThai = TrangThaiHieuLuc.HIEU_LUC;

    @Column(name = "ngay_ngung")
    private LocalDate ngayNgung;

    @Column(name = "ly_do_ngung", length = 255)
    private String lyDoNgung;
}
