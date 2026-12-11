package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "can_ho")
@Getter
@Setter
@NoArgsConstructor
public class CanHo extends BaseEntity {

    @Column(name = "ma_can_ho", nullable = false, unique = true, length = 20)
    private String maCanHo;

    @Column(name = "toa_nha", nullable = false, length = 20)
    private String toaNha;

    @Column(name = "tang", nullable = false)
    private Integer tang;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiHieuLuc trangThai = TrangThaiHieuLuc.HIEU_LUC;

    @Column(name = "ghi_chu", length = 255)
    private String ghiChu;
}
