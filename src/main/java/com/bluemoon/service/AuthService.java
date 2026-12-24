package com.bluemoon.service;

import com.bluemoon.dto.DangNhapRequest;
import com.bluemoon.dto.DangNhapResponse;
import com.bluemoon.dto.TaiKhoanDTO;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.NguoiDung;
import com.bluemoon.repository.NguoiDungRepository;
import com.bluemoon.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;

/** BM-US-002: đăng nhập, đăng xuất; từ chối tài khoản Chờ duyệt / Từ chối / Bị khóa (AC-001D, AC-002B). */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** Băm giả để thời gian phản hồi khi sai tên đăng nhập gần bằng khi sai mật khẩu. */
    private static final String BAM_GIA = "$2a$10$0FyAn2i94nV6ohhSYCCA3.pz8QXbNbQkCzZ779sUl/f9rergPmh2.";

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final NhatKyService nhatKyService;
    private final GioiHanDangNhap gioiHanDangNhap;

    @Transactional(readOnly = true)
    public DangNhapResponse dangNhap(DangNhapRequest req) {
        String ten = req.tenDangNhap().trim().toLowerCase(Locale.ROOT);
        gioiHanDangNhap.kiemTra(ten);
        NguoiDung nd = nguoiDungRepository.findByTenDangNhap(ten).orElse(null);
        boolean dungMatKhau = passwordEncoder.matches(req.matKhau(), nd == null ? BAM_GIA : nd.getMatKhau());
        if (nd == null || !dungMatKhau) {
            gioiHanDangNhap.ghiSai(ten);
            throw new LoiNghiepVu(HttpStatus.UNAUTHORIZED, "SAI_THONG_TIN_DANG_NHAP",
                    "Tên đăng nhập hoặc mật khẩu không đúng.");
        }
        gioiHanDangNhap.xoa(ten);
        switch (nd.getTrangThai()) {
            case CHO_DUYET -> throw new LoiNghiepVu(HttpStatus.FORBIDDEN, "TAI_KHOAN_CHO_DUYET",
                    "Tài khoản đang chờ quản trị duyệt. Bạn chưa thể vào khu vực nghiệp vụ.");
            case TU_CHOI -> throw new LoiNghiepVu(HttpStatus.FORBIDDEN, "TAI_KHOAN_BI_TU_CHOI",
                    "Yêu cầu đăng ký đã bị từ chối" + (nd.getLyDoTuChoi() == null ? "." : ". Lý do: " + nd.getLyDoTuChoi()));
            case KHOA -> throw new LoiNghiepVu(HttpStatus.FORBIDDEN, "TAI_KHOAN_BI_KHOA",
                    "Tài khoản đã bị khóa. Vui lòng liên hệ quản trị.");
            case HOAT_DONG -> { }
        }
        Instant hetHan = jwtUtils.tinhThoiDiemHetHan();
        return new DangNhapResponse(jwtUtils.taoToken(nd, hetHan), hetHan, TaiKhoanDTO.tu(nd));
    }

    /** Đăng xuất: tăng token_version nên mọi token đã cấp cho tài khoản này hết hiệu lực (AC-002C). */
    @Transactional
    public void dangXuat(Long nguoiDungId) {
        NguoiDung nd = nguoiDungRepository.findById(nguoiDungId)
                .orElseThrow(() -> LoiNghiepVu.khongTimThay("tài khoản"));
        nd.huyCacPhienCu();
        nhatKyService.ghi(nd.getId(), "DANG_XUAT", "NGUOI_DUNG", nd.getId(), "Đăng xuất " + nd.getTenDangNhap());
    }
}
