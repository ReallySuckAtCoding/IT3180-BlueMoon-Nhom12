package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * Sprint 5 – Thông báo trong ứng dụng (chưa có email/SMS). Hai loại: QUA_HAN_PHI (hộ quá hạn phí bắt buộc) và
 * DOT_DONG_GOP_MOI (mở đợt đóng góp mới). khoaChongTrung là UNIQUE nên cùng một sự kiện chỉ sinh một thông báo
 * dù chạy quét nhiều lần hoặc nhiều tiến trình cùng lúc.
 */
@Entity
@Table(name = "thong_bao_ung_dung", uniqueConstraints = @UniqueConstraint(name = "uq_tbud_khoa", columnNames = "khoa_chong_trung"))
@Getter
@Setter
@NoArgsConstructor
public class ThongBaoUngDung {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loai", nullable = false, length = 30)
    private String loai;

    @Column(name = "tieu_de", nullable = false, length = 150)
    private String tieuDe;

    @Column(name = "noi_dung", nullable = false, length = 500)
    private String noiDung;

    @Column(name = "lien_ket", length = 200)
    private String lienKet;

    @Column(name = "doi_tuong", nullable = false, length = 30)
    private String doiTuong;

    @Column(name = "doi_tuong_id")
    private Long doiTuongId;

    @Column(name = "khoa_chong_trung", nullable = false, length = 80)
    private String khoaChongTrung;

    /** Quyền cần có để thấy thông báo (Quản trị thấy tất cả). */
    @Enumerated(EnumType.STRING)
    @Column(name = "quyen_nhan", nullable = false, length = 30)
    private Quyen quyenNhan;

    @Column(name = "thoi_diem_tao", nullable = false)
    private LocalDateTime thoiDiemTao;
}
