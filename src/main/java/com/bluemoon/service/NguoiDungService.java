package com.bluemoon.service;

import com.bluemoon.dto.*;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.*;
import com.bluemoon.repository.NguoiDungRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** BM-US-001 (đăng ký, duyệt), BM-US-003 (đổi mật khẩu), BM-US-004 (hồ sơ), BM-US-005 (phân quyền, khóa). */
@Service
@RequiredArgsConstructor
public class NguoiDungService {

    private final NguoiDungRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final ChinhSachMatKhau chinhSachMatKhau;
    private final NhatKyService nhatKyService;

    // ---------------- US-001: đăng ký ----------------
    @Transactional
    public TaiKhoanDTO dangKy(DangKyRequest req) {
        String ten = req.tenDangNhap().trim().toLowerCase(Locale.ROOT);
        if (repository.existsByTenDangNhap(ten)) {
            throw LoiNghiepVu.xungDotTruong("TEN_DANG_NHAP_DA_TON_TAI", "tenDangNhap",
                    "Tên đăng nhập đã được sử dụng. Vui lòng chọn tên khác.");
        }
        chinhSachMatKhau.kiemTra("matKhau", req.matKhau());
        if (!req.matKhau().equals(req.xacNhanMatKhau())) {
            throw LoiNghiepVu.duLieuSai("xacNhanMatKhau", "Mật khẩu xác nhận không khớp.");
        }
        NguoiDung nd = new NguoiDung();
        nd.setTenDangNhap(ten);
        nd.setHoTen(req.hoTen().trim());
        nd.setSoDienThoai(rongThanhNull(req.soDienThoai()));
        nd.setEmail(rongThanhNull(req.email()));
        nd.setMatKhau(passwordEncoder.encode(req.matKhau()));
        nd.setTrangThai(TrangThaiTaiKhoan.CHO_DUYET);
        nd.setVaiTro(null);
        nd = repository.save(nd);
        nhatKyService.ghi(null, "DANG_KY", "NGUOI_DUNG", nd.getId(), "Yêu cầu đăng ký mới: " + ten);
        return TaiKhoanDTO.tu(nd);
    }

    // ---------------- US-001/005: danh sách, duyệt, từ chối ----------------
    @Transactional(readOnly = true)
    public TrangKetQua<TaiKhoanDTO> timKiem(TrangThaiTaiKhoan trangThai, String tuKhoa, int page, int size) {
        kiemTraPhanTrang(page, size);
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        return TrangKetQua.tu(repository.timKiem(trangThai, tk,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by("id")))), TaiKhoanDTO::tu);
    }

    @Transactional(readOnly = true)
    public TaiKhoanDTO chiTiet(Long id) {
        return TaiKhoanDTO.tu(tim(id));
    }

    @Transactional
    public TaiKhoanDTO duyet(Long id, PhanQuyenRequest req, Long nguoiDuyetId) {
        NguoiDung nd = tim(id);
        if (nd.getTrangThai() != TrangThaiTaiKhoan.CHO_DUYET) {
            throw LoiNghiepVu.xungDot("TRANG_THAI_KHONG_HOP_LE",
                    "Yêu cầu này không còn ở trạng thái Chờ duyệt. Tải lại danh sách để xem trạng thái mới.");
        }
        apDungPhanQuyen(nd, req);
        nd.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        nd.setNguoiDuyetId(nguoiDuyetId);
        nd.setThoiDiemDuyet(LocalDateTime.now());
        nd.setLyDoTuChoi(null);
        nhatKyService.ghi(nguoiDuyetId, "DUYET_TAI_KHOAN", "NGUOI_DUNG", nd.getId(),
                "Duyệt " + nd.getTenDangNhap() + ", vai trò " + nd.getVaiTro() + ", quyền " + moTaQuyen(nd));
        return TaiKhoanDTO.tu(nd);
    }

    @Transactional
    public TaiKhoanDTO tuChoi(Long id, TuChoiRequest req, Long nguoiDuyetId) {
        NguoiDung nd = tim(id);
        if (nd.getTrangThai() != TrangThaiTaiKhoan.CHO_DUYET) {
            throw LoiNghiepVu.xungDot("TRANG_THAI_KHONG_HOP_LE",
                    "Yêu cầu này không còn ở trạng thái Chờ duyệt. Tải lại danh sách để xem trạng thái mới.");
        }
        nd.setTrangThai(TrangThaiTaiKhoan.TU_CHOI);
        nd.setLyDoTuChoi(req.lyDo().trim());
        nd.setNguoiDuyetId(nguoiDuyetId);
        nd.setThoiDiemDuyet(LocalDateTime.now());
        nd.setVaiTro(null);
        nd.getDanhSachQuyen().clear();
        nhatKyService.ghi(nguoiDuyetId, "TU_CHOI_TAI_KHOAN", "NGUOI_DUNG", nd.getId(),
                "Từ chối " + nd.getTenDangNhap() + ". Lý do: " + nd.getLyDoTuChoi());
        return TaiKhoanDTO.tu(nd);
    }

    // ---------------- US-005: đổi vai trò, khóa, mở khóa ----------------
    @Transactional
    public TaiKhoanDTO doiVaiTro(Long id, PhanQuyenRequest req, Long nguoiThucHienId) {
        NguoiDung nd = tim(id);
        if (nd.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG && nd.getTrangThai() != TrangThaiTaiKhoan.KHOA) {
            throw LoiNghiepVu.xungDot("TRANG_THAI_KHONG_HOP_LE",
                    "Chỉ phân quyền cho tài khoản đã duyệt. Dùng chức năng Duyệt cho yêu cầu Chờ duyệt.");
        }
        if (nd.getId().equals(nguoiThucHienId)) {
            throw LoiNghiepVu.xungDot("KHONG_TU_DOI_QUYEN", "Không thể tự đổi vai trò của chính mình.");
        }
        String truoc = nd.getVaiTro() + " " + moTaQuyen(nd);
        apDungPhanQuyen(nd, req);
        nd.huyCacPhienCu();
        nhatKyService.ghi(nguoiThucHienId, "DOI_VAI_TRO", "NGUOI_DUNG", nd.getId(),
                "Đổi quyền " + nd.getTenDangNhap() + ": " + truoc + " → " + nd.getVaiTro() + " " + moTaQuyen(nd)
                        + ". Đã hủy phiên cũ.");
        return TaiKhoanDTO.tu(nd);
    }

    @Transactional
    public TaiKhoanDTO khoa(Long id, Long nguoiThucHienId) {
        NguoiDung nd = tim(id);
        if (nd.getId().equals(nguoiThucHienId)) {
            throw LoiNghiepVu.xungDot("KHONG_TU_KHOA", "Không thể tự khóa tài khoản của chính mình.");
        }
        if (nd.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG) {
            throw LoiNghiepVu.xungDot("TRANG_THAI_KHONG_HOP_LE", "Chỉ khóa được tài khoản đang Hoạt động.");
        }
        nd.setTrangThai(TrangThaiTaiKhoan.KHOA);
        nd.huyCacPhienCu();
        nhatKyService.ghi(nguoiThucHienId, "KHOA_TAI_KHOAN", "NGUOI_DUNG", nd.getId(), "Khóa " + nd.getTenDangNhap());
        return TaiKhoanDTO.tu(nd);
    }

    @Transactional
    public TaiKhoanDTO moKhoa(Long id, Long nguoiThucHienId) {
        NguoiDung nd = tim(id);
        if (nd.getTrangThai() != TrangThaiTaiKhoan.KHOA) {
            throw LoiNghiepVu.xungDot("TRANG_THAI_KHONG_HOP_LE", "Tài khoản không ở trạng thái Bị khóa.");
        }
        nd.setTrangThai(TrangThaiTaiKhoan.HOAT_DONG);
        nhatKyService.ghi(nguoiThucHienId, "MO_KHOA_TAI_KHOAN", "NGUOI_DUNG", nd.getId(), "Mở khóa " + nd.getTenDangNhap());
        return TaiKhoanDTO.tu(nd);
    }

    // ---------------- US-004: hồ sơ cá nhân ----------------
    @Transactional(readOnly = true)
    public TaiKhoanDTO hoSo(Long id) {
        return TaiKhoanDTO.tu(tim(id));
    }

    @Transactional
    public TaiKhoanDTO capNhatHoSo(Long id, CapNhatHoSoRequest req) {
        NguoiDung nd = tim(id);
        nd.setHoTen(req.hoTen().trim());
        nd.setSoDienThoai(rongThanhNull(req.soDienThoai()));
        nd.setEmail(rongThanhNull(req.email()));
        nhatKyService.ghi(id, "CAP_NHAT_HO_SO", "NGUOI_DUNG", id, "Cập nhật hồ sơ cá nhân");
        return TaiKhoanDTO.tu(nd);
    }

    // ---------------- US-003: đổi mật khẩu của chính mình ----------------
    @Transactional
    public void doiMatKhau(Long id, DoiMatKhauRequest req) {
        NguoiDung nd = tim(id);
        if (!passwordEncoder.matches(req.matKhauHienTai(), nd.getMatKhau())) {
            throw LoiNghiepVu.duLieuSai("matKhauHienTai", "Mật khẩu hiện tại không đúng.");
        }
        chinhSachMatKhau.kiemTra("matKhauMoi", req.matKhauMoi());
        if (!req.matKhauMoi().equals(req.xacNhanMatKhauMoi())) {
            throw LoiNghiepVu.duLieuSai("xacNhanMatKhauMoi", "Mật khẩu xác nhận không khớp.");
        }
        if (req.matKhauMoi().equals(req.matKhauHienTai())) {
            throw LoiNghiepVu.duLieuSai("matKhauMoi", "Mật khẩu mới phải khác mật khẩu hiện tại.");
        }
        nd.setMatKhau(passwordEncoder.encode(req.matKhauMoi()));
        nd.huyCacPhienCu();
        nhatKyService.ghi(id, "DOI_MAT_KHAU", "NGUOI_DUNG", id, "Đổi mật khẩu; đã hủy các phiên cũ");
    }

    // ---------------- hỗ trợ ----------------
    private void apDungPhanQuyen(NguoiDung nd, PhanQuyenRequest req) {
        Set<Quyen> quyen = EnumSet.noneOf(Quyen.class);
        if (req.danhSachQuyen() != null) {
            quyen.addAll(req.danhSachQuyen());
        }
        if (req.vaiTro() == VaiTro.THANH_VIEN_BQT && quyen.isEmpty()) {
            throw LoiNghiepVu.duLieuSai("danhSachQuyen", "Chọn ít nhất một quyền nghiệp vụ cho Thành viên BQT.");
        }
        if (quyen.contains(Quyen.HO_DAN_SUA)) {
            quyen.add(Quyen.HO_DAN_XEM); // sửa hồ sơ bao hàm xem
        }
        if (quyen.contains(Quyen.KHOAN_THU_CAU_HINH)) {
            quyen.add(Quyen.KHOAN_THU_XEM); // cấu hình phí bao hàm xem (Sprint 2)
        }
        if (quyen.contains(Quyen.THU_TIEN)) {
            quyen.add(Quyen.KHOAN_THU_XEM); // người thu phải thấy bảng kê, đợt và phiếu thu (Sprint 3, dự thảo D13)
        }
        nd.setVaiTro(req.vaiTro());
        nd.getDanhSachQuyen().clear();
        if (req.vaiTro() == VaiTro.THANH_VIEN_BQT) {
            nd.getDanhSachQuyen().addAll(quyen);
        }
    }

    private String moTaQuyen(NguoiDung nd) {
        return nd.quyenHieuLuc().stream().map(Enum::name).sorted().collect(Collectors.joining(",", "[", "]"));
    }

    private NguoiDung tim(Long id) {
        return repository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("tài khoản"));
    }

    static String rongThanhNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    static void kiemTraPhanTrang(int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new LoiNghiepVu(HttpStatus.BAD_REQUEST, "DU_LIEU_KHONG_HOP_LE",
                    "Tham số phân trang không hợp lệ (page ≥ 0, 1 ≤ size ≤ 100).");
        }
    }
}
