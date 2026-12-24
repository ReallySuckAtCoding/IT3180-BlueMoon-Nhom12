package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

/** Đợt vận động đóng góp tự nguyện (US-012, QD-11). Không sinh khoản nợ cho hộ (AC-012B). */
@Entity
@Table(name = "dot_dong_gop")
@Getter
@Setter
@NoArgsConstructor
public class DotDongGop extends BaseEntity {

    @Column(name = "ma_dot", unique = true, length = 20)
    private String maDot;

    @Column(name = "ten", nullable = false, length = 150)
    private String ten;

    @Column(name = "muc_dich", nullable = false, length = 1000)
    private String mucDich;

    @Column(name = "tu_ngay", nullable = false)
    private LocalDate tuNgay;

    /** Ngày kết thúc dự kiến, tính cả ngày này (MH-02: kết thúc ≥ bắt đầu). */
    @Column(name = "den_ngay", nullable = false)
    private LocalDate denNgay;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false, length = 15)
    private TrangThaiDotDongGop trangThai = TrangThaiDotDongGop.DANG_MO;

    @Column(name = "ngay_ket_thuc_thuc_te")
    private LocalDate ngayKetThucThucTe;

    @Column(name = "nguoi_tao_id")
    private Long nguoiTaoId;

    /** Sprint 5 (MH-10): mục tiêu tiền của đợt, không bắt buộc. Chỉ để so sánh tiến độ, không sinh nợ cho hộ nào. */
    @Column(name = "muc_tieu", precision = 14, scale = 0)
    private java.math.BigDecimal mucTieu;
}
