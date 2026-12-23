package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/**
 * Sprint 5 – Audit log (nhật ký kiểm toán): ai, lúc nào, thao tác gì, trên đối tượng nào, kết quả ra sao.
 * Chỉ thêm mới: entity @Immutable (Hibernate không phát UPDATE), repository không có hàm sửa/xóa, API chỉ đọc,
 * và MySQL có trigger chặn UPDATE/DELETE (database/schema_sprint5_01_kiem_toan.sql).
 * Không lưu mật khẩu, JWT, số điện thoại hay CCCD; mô tả chỉ ghi mã đối tượng và tên trường bị đổi.
 */
@Entity
@Immutable
@Table(name = "nhat_ky_kiem_toan", indexes = {
        @Index(name = "idx_nkkt_thoi_diem", columnList = "thoi_diem"),
        @Index(name = "idx_nkkt_doi_tuong", columnList = "doi_tuong, doi_tuong_id")})
@Getter
@Setter
@NoArgsConstructor
public class NhatKyKiemToan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "thoi_diem", nullable = false)
    private LocalDateTime thoiDiem;

    @Column(name = "nguoi_thuc_hien_id")
    private Long nguoiThucHienId;

    @Column(name = "ten_dang_nhap", length = 50)
    private String tenDangNhap;

    @Column(name = "vai_tro", length = 20)
    private String vaiTro;

    @Column(name = "loai_thao_tac", nullable = false, length = 50)
    private String loaiThaoTac;

    @Column(name = "doi_tuong", nullable = false, length = 50)
    private String doiTuong;

    @Column(name = "doi_tuong_id")
    private Long doiTuongId;

    @Column(name = "ma_doi_tuong", length = 60)
    private String maDoiTuong;

    @Enumerated(EnumType.STRING)
    @Column(name = "ket_qua", nullable = false, length = 15)
    private KetQuaThaoTac ketQua;

    @Column(name = "ma_loi", length = 60)
    private String maLoi;

    @Column(name = "mo_ta", nullable = false, length = 500)
    private String moTa;

    @Column(name = "dia_chi_ip", length = 45)
    private String diaChiIp;
}
