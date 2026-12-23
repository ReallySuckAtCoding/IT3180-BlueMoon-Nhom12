package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/**
 * Bản ghi tạm trú/tạm vắng trong khoảng [tuNgay, denNgay] TÍNH CẢ NGÀY KẾT THÚC (Sprint 5 – LG-21, đề xuất D28; trước đó là
 * [tuNgay, denNgay) nên không ghi được tạm vắng đúng 1 ngày). Không xóa, chỉ kết thúc (US-009, QD-07).
 */
@Entity
@Table(name = "tam_tru_tam_vang")
@Getter
@Setter
@NoArgsConstructor
public class TamTruTamVang extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "nhan_khau_id", nullable = false)
    private NhanKhau nhanKhau;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "ho_dan_id", nullable = false)
    private HoDan hoDan;

    @Enumerated(EnumType.STRING)
    @Column(name = "loai", nullable = false, length = 10)
    private LoaiTamTruTamVang loai;

    @Column(name = "tu_ngay", nullable = false)
    private LocalDate tuNgay;

    @Column(name = "den_ngay")
    private LocalDate denNgay;

    @Column(name = "dia_chi", nullable = false, length = 255)
    private String diaChi;

    @Column(name = "ly_do", nullable = false, length = 255)
    private String lyDo;

    @Column(name = "nguoi_ghi_id")
    private Long nguoiGhiId;

    public boolean hieuLucTai(LocalDate ngay) {
        return !tuNgay.isAfter(ngay) && (denNgay == null || !denNgay.isBefore(ngay));
    }
}
