package com.bluemoon.service.kiemtoan;

import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.KetQuaThaoTac;
import com.bluemoon.model.NhatKyKiemToan;
import com.bluemoon.repository.NhatKyKiemToanRepository;
import com.bluemoon.security.NguoiDungHienTai;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

/**
 * Sprint 5 – Audit log (Phần 01). Ghi vết thao tác quan trọng: sửa/tạo/ngừng hộ, ghi nhận thu phí, ghi nhận đóng góp,
 * và mọi yêu cầu ghi bị từ chối quyền. Mỗi bản ghi có người thực hiện, thời điểm, loại thao tác, đối tượng, kết quả.
 * <p>
 * - Ghi trong giao dịch riêng (REQUIRES_NEW): thao tác thất bại bị rollback nhưng bản ghi "Thất bại" vẫn còn.
 * - Không ghi dữ liệu nhạy cảm: mô tả đi qua {@link #lamSach(String)} (xóa JWT, chuỗi Bearer, mật khẩu, CCCD, SĐT).
 * - Không có chức năng sửa/xóa (xem NhatKyKiemToanRepository).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KiemToanService {

    /** Mô tả ngắn của đối tượng dùng khi ghi kết quả. */
    public record DoiTuong(Long id, String ma, String moTa) {
        public static DoiTuong cua(Long id, String ma, String moTa) { return new DoiTuong(id, ma, moTa); }
    }

    public record NhatKyDTO(Long id, LocalDateTime thoiDiem, Long nguoiThucHienId, String tenDangNhap, String vaiTro,
                            String loaiThaoTac, String doiTuong, Long doiTuongId, String maDoiTuong, String ketQua,
                            String tenKetQua, String maLoi, String moTa) {
    }

    private static final Pattern JWT = Pattern.compile("eyJ[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]*");
    private static final Pattern BEARER = Pattern.compile("(?i)bearer\\s+\\S+");
    private static final Pattern MAT_KHAU = Pattern.compile("(?i)(mat_?khau|matKhau|password|secret|token)\\s*[:=]\\s*\\S+");
    private static final Pattern SO_DAI = Pattern.compile("(?<![\\w-])0\\d{9}(?!\\d)|(?<!\\d)\\d{12}(?!\\d)");

    private final NhatKyKiemToanRepository repository;

    /** Xóa thông tin nhạy cảm khỏi mô tả trước khi lưu. */
    public static String lamSach(String s) {
        if (s == null) return "";
        String r = JWT.matcher(s).replaceAll("[đã ẩn token]");
        r = BEARER.matcher(r).replaceAll("Bearer [đã ẩn]");
        r = MAT_KHAU.matcher(r).replaceAll("$1=[đã ẩn]");
        r = SO_DAI.matcher(r).replaceAll("[đã ẩn số]");
        return r.length() > 500 ? r.substring(0, 500) : r;
    }

    /** Ghi một bản ghi kiểm toán; lỗi khi ghi chỉ log, không làm hỏng thao tác chính. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ghi(String loai, String doiTuong, Long doiTuongId, String ma, KetQuaThaoTac ketQua, String maLoi, String moTa) {
        try {
            NhatKyKiemToan n = new NhatKyKiemToan();
            n.setThoiDiem(LocalDateTime.now());
            Authentication a = SecurityContextHolder.getContext().getAuthentication();
            if (a != null && a.getPrincipal() instanceof NguoiDungHienTai nd) {
                n.setNguoiThucHienId(nd.id());
                n.setTenDangNhap(nd.tenDangNhap());
                n.setVaiTro(nd.vaiTro() == null ? null : nd.vaiTro().name());
            }
            n.setLoaiThaoTac(loai);
            n.setDoiTuong(doiTuong);
            n.setDoiTuongId(doiTuongId);
            n.setMaDoiTuong(ma);
            n.setKetQua(ketQua);
            n.setMaLoi(maLoi);
            n.setMoTa(lamSach(moTa));
            n.setDiaChiIp(diaChiIp());
            repository.save(n);
        } catch (RuntimeException e) {
            log.error("Không ghi được nhật ký kiểm toán {} {}", loai, doiTuong, e);
        }
    }

    /**
     * Chạy một thao tác và ghi kết quả: thành công → THANH_CONG + mô tả từ kết quả; LoiNghiepVu → THAT_BAI (403 → TU_CHOI)
     * kèm mã lỗi; lỗi khác → THAT_BAI LOI_HE_THONG. Ngoại lệ được ném lại nguyên vẹn để API trả đúng mã HTTP.
     */
    public <T> T thucHien(String loai, String doiTuong, DoiTuong truoc, Supplier<T> thaoTac, Function<T, DoiTuong> sau) {
        T kq;
        try {
            kq = thaoTac.get();
        } catch (LoiNghiepVu e) {
            KetQuaThaoTac k = e.getTrangThaiHttp() == HttpStatus.FORBIDDEN ? KetQuaThaoTac.TU_CHOI : KetQuaThaoTac.THAT_BAI;
            ghi(loai, doiTuong, truoc.id(), truoc.ma(), k, e.getMaLoi(), truoc.moTa() + " – " + e.getMessage());
            throw e;
        } catch (RuntimeException e) {
            ghi(loai, doiTuong, truoc.id(), truoc.ma(), KetQuaThaoTac.THAT_BAI, "LOI_HE_THONG", truoc.moTa() + " – lỗi hệ thống");
            throw e;
        }
        DoiTuong d = sau.apply(kq);
        ghi(loai, doiTuong, d.id(), d.ma(), KetQuaThaoTac.THANH_CONG, null, d.moTa());
        return kq;
    }

    @Transactional(readOnly = true)
    public TrangKetQua<NhatKyDTO> timKiem(String loai, String doiTuong, String ketQua, String tenDangNhap,
                                          LocalDate tuNgay, LocalDate denNgay, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw LoiNghiepVu.duLieuSai("size", "Tham số phân trang không hợp lệ (page ≥ 0, 1 ≤ size ≤ 100).");
        }
        if (tuNgay != null && denNgay != null && denNgay.isBefore(tuNgay)) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Đến ngày không được trước từ ngày.");
        }
        KetQuaThaoTac kq = null;
        if (ketQua != null && !ketQua.isBlank()) {
            try {
                kq = KetQuaThaoTac.valueOf(ketQua.trim());
            } catch (IllegalArgumentException e) {
                throw LoiNghiepVu.duLieuSai("ketQua", "Kết quả phải là THANH_CONG, THAT_BAI hoặc TU_CHOI.");
            }
        }
        return TrangKetQua.tu(repository.timKiem(rong(loai), rong(doiTuong), kq, rong(tenDangNhap),
                tuNgay == null ? null : tuNgay.atStartOfDay(), denNgay == null ? null : denNgay.plusDays(1).atStartOfDay(),
                PageRequest.of(page, size)), KiemToanService::sangDTO);
    }

    static NhatKyDTO sangDTO(NhatKyKiemToan n) {
        return new NhatKyDTO(n.getId(), n.getThoiDiem(), n.getNguoiThucHienId(), n.getTenDangNhap(), n.getVaiTro(), n.getLoaiThaoTac(),
                n.getDoiTuong(), n.getDoiTuongId(), n.getMaDoiTuong(), n.getKetQua().name(), n.getKetQua().getTen(), n.getMaLoi(), n.getMoTa());
    }

    private static String rong(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String diaChiIp() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes sra) {
            HttpServletRequest r = sra.getRequest();
            return r.getRemoteAddr();
        }
        return null;
    }
}
