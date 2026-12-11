package com.bluemoon.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "nguoi_dung")
@Getter
@Setter
@NoArgsConstructor
public class NguoiDung extends BaseEntity {

    @Column(name = "ten_dang_nhap", nullable = false, unique = true, length = 32)
    private String tenDangNhap;

    @Column(name = "mat_khau", nullable = false, length = 100)
    private String matKhau;

    @Column(name = "ho_ten", nullable = false, length = 100)
    private String hoTen;

    @Column(name = "so_dien_thoai", length = 15)
    private String soDienThoai;

    @Column(name = "email", length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "vai_tro", length = 30)
    private VaiTro vaiTro;

    @Enumerated(EnumType.STRING)
    @Column(name = "trang_thai", nullable = false)
    private TrangThaiTaiKhoan trangThai = TrangThaiTaiKhoan.CHO_DUYET;

    @Column(name = "nguoi_duyet_id")
    private Long nguoiDuyetId;

    @Column(name = "thoi_diem_duyet")
    private LocalDateTime thoiDiemDuyet;

    @Column(name = "ly_do_tu_choi", length = 255)
    private String lyDoTuChoi;

    /** Tăng mỗi khi phải hủy các phiên cũ (đăng xuất, đổi mật khẩu, đổi quyền, khóa) – QD-04. */
    @Column(name = "token_version", nullable = false)
    private int tokenVersion = 0;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "nguoi_dung_quyen", joinColumns = @JoinColumn(name = "nguoi_dung_id"))
    @Column(name = "ma_quyen", length = 50)
    @Enumerated(EnumType.STRING)
    private Set<Quyen> danhSachQuyen = new HashSet<>();

    /** Quyền hiệu lực: Quản trị có toàn bộ quyền nghiệp vụ. */
    public Set<Quyen> quyenHieuLuc() {
        if (vaiTro == VaiTro.QUAN_TRI) {
            return EnumSet.allOf(Quyen.class);
        }
        return danhSachQuyen.isEmpty() ? EnumSet.noneOf(Quyen.class) : EnumSet.copyOf(danhSachQuyen);
    }

    public void huyCacPhienCu() {
        this.tokenVersion++;
    }
}
