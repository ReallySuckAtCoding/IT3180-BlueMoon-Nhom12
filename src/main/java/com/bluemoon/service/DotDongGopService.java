package com.bluemoon.service;

import com.bluemoon.dto.DotDongGopDTO;
import com.bluemoon.dto.DotDongGopRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.TrangThaiDotDongGop;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * BM-US-012 Đợt đóng góp tự nguyện (QD-11):
 * - AC-012A: đợt có mã riêng DOT-yyyy-nn, đánh dấu tự nguyện.
 * - AC-012B: không có bảng/khoản nợ nào sinh từ đợt; hộ chưa tham gia không bị ghi nợ, kể cả khi qua ngày kết thúc.
 * - AC-012C: đợt đã có giao dịch không xóa được (409), chỉ kết thúc/ngừng nhận.
 */
@Service
@RequiredArgsConstructor
public class DotDongGopService {

    private final DotDongGopRepository repository;
    private final GiaoDichDongGopRepository giaoDichRepository;
    private final NhatKyService nhatKyService;
    private final com.bluemoon.service.thongbao.ThongBaoUngDungService thongBaoService;

    @Transactional(readOnly = true)
    public TrangKetQua<DotDongGopDTO> danhSach(TrangThaiDotDongGop trangThai, String tuKhoa, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        return TrangKetQua.tu(repository.timKiem(trangThai, tk,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tuNgay").and(Sort.by(Sort.Direction.DESC, "id")))), this::sangDTO);
    }

    @Transactional(readOnly = true)
    public DotDongGopDTO chiTiet(Long id) {
        return sangDTO(tim(id));
    }

    /** LG-19 (Sprint 5, đề xuất D29): ngày bắt đầu được lùi tối đa 30 ngày so với hôm nay để ghi đợt vừa phát động. */
    public static final int SO_NGAY_LUI_TOI_DA = 30;

    @Transactional
    public DotDongGopDTO tao(DotDongGopRequest req, Long nguoiThucHienId) {
        if (req.denNgay().isBefore(req.tuNgay())) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Ngày kết thúc không được nhỏ hơn ngày bắt đầu.");
        }
        LocalDate homNay = LocalDate.now();
        // LG-19: không tạo đợt đã kết thúc (vừa tạo đã "Quá ngày kết thúc") hoặc bắt đầu quá xa trong quá khứ
        if (req.denNgay().isBefore(homNay)) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Ngày kết thúc " + DinhDang.ngay(req.denNgay())
                    + " đã qua. Đợt mới phải kết thúc từ hôm nay (" + DinhDang.ngay(homNay) + ") trở đi.");
        }
        LocalDate somNhat = homNay.minusDays(SO_NGAY_LUI_TOI_DA);
        if (req.tuNgay().isBefore(somNhat)) {
            throw LoiNghiepVu.duLieuSai("tuNgay", "Ngày bắt đầu chỉ được lùi tối đa " + SO_NGAY_LUI_TOI_DA
                    + " ngày so với hôm nay (từ " + DinhDang.ngay(somNhat) + ").");
        }
        // LG-20: chặn đợt trùng tên và trùng/giao khoảng ngày với đợt đã có
        String tenChuan = req.ten().trim().replaceAll("\\s+", " ");
        repository.cungTen(tenChuan.toLowerCase(java.util.Locale.ROOT)).stream()
                .filter(k -> !k.getTuNgay().isAfter(req.denNgay()) && !req.tuNgay().isAfter(k.getDenNgay()))
                .findFirst()
                .ifPresent(k -> {
                    throw LoiNghiepVu.xungDotTruong("DOT_DONG_GOP_TRUNG", "ten", "Đã có đợt " + k.getMaDot() + " cùng tên \""
                            + k.getTen() + "\" từ " + DinhDang.ngay(k.getTuNgay()) + " đến " + DinhDang.ngay(k.getDenNgay())
                            + ", trùng khoảng thời gian. Đổi tên hoặc chọn thời gian khác.");
                });
        DotDongGop d = new DotDongGop();
        d.setMucTieu(req.mucTieu());
        d.setTen(tenChuan);
        d.setMucDich(req.mucDich().trim());
        d.setTuNgay(req.tuNgay());
        d.setDenNgay(req.denNgay());
        d.setNguoiTaoId(nguoiThucHienId);
        d = repository.save(d);
        // Mã duy nhất theo năm bắt đầu: DOT-2026-01, DOT-2026-02… (UNIQUE ma_dot chặn trùng nếu lưu đồng thời)
        String tienTo = "DOT-" + req.tuNgay().getYear() + "-";
        long stt = repository.maDotTheoTienTo(tienTo).stream()
                .mapToLong(m -> { try { return Long.parseLong(m.substring(tienTo.length())); } catch (NumberFormatException e) { return 0; } })
                .max().orElse(0) + 1;
        d.setMaDot(tienTo + String.format("%02d", stt));
        repository.saveAndFlush(d);
        thongBaoService.dotMoi(d); // Sprint 5: thông báo trong ứng dụng khi mở đợt mới (Phần 04)
        nhatKyService.ghi(nguoiThucHienId, "TAO_DOT_DONG_GOP", "DOT_DONG_GOP", d.getId(),
                "Tạo đợt " + d.getMaDot() + " \"" + d.getTen() + "\" từ " + DinhDang.ngay(d.getTuNgay()) + " đến " + DinhDang.ngay(d.getDenNgay()));
        return sangDTO(d);
    }

    @Transactional
    public DotDongGopDTO ketThuc(Long id, Long nguoiThucHienId) {
        DotDongGop d = tim(id);
        if (d.getTrangThai() == TrangThaiDotDongGop.DA_KET_THUC) {
            throw LoiNghiepVu.xungDot("DOT_DA_KET_THUC", "Đợt " + d.getMaDot() + " đã kết thúc từ " + DinhDang.ngay(d.getNgayKetThucThucTe()) + ".");
        }
        d.setTrangThai(TrangThaiDotDongGop.DA_KET_THUC);
        d.setNgayKetThucThucTe(LocalDate.now());
        nhatKyService.ghi(nguoiThucHienId, "KET_THUC_DOT_DONG_GOP", "DOT_DONG_GOP", d.getId(),
                "Kết thúc đợt " + d.getMaDot() + ", ngừng nhận giao dịch mới");
        return sangDTO(d);
    }

    @Transactional
    public void xoa(Long id, Long nguoiThucHienId) {
        DotDongGop d = tim(id);
        long soGd = giaoDichRepository.countByDotDongGopId(id);
        if (soGd > 0) {
            throw LoiNghiepVu.xungDot("DOT_DA_CO_GIAO_DICH", "Đợt " + d.getMaDot() + " đã có " + soGd
                    + " giao dịch nên không xóa được để giữ lịch sử. Dùng Kết thúc đợt.");
        }
        repository.delete(d);
        nhatKyService.ghi(nguoiThucHienId, "XOA_DOT_DONG_GOP", "DOT_DONG_GOP", id,
                "Xóa đợt " + d.getMaDot() + " \"" + d.getTen() + "\" (chưa có giao dịch)");
    }

    private DotDongGop tim(Long id) {
        return repository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("đợt đóng góp"));
    }

    private DotDongGopDTO sangDTO(DotDongGop d) {
        LocalDate homNay = LocalDate.now();
        String hienThi;
        if (d.getTrangThai() == TrangThaiDotDongGop.DA_KET_THUC) hienThi = "DA_KET_THUC";
        else if (homNay.isBefore(d.getTuNgay())) hienThi = "CHUA_BAT_DAU";
        else if (homNay.isAfter(d.getDenNgay())) hienThi = "QUA_HAN";
        else hienThi = "DANG_MO";
        long soGd = giaoDichRepository.countByDotDongGopId(d.getId());
        return new DotDongGopDTO(d.getId(), d.getMaDot(), d.getTen(), d.getMucDich(), d.getTuNgay(), d.getDenNgay(),
                d.getTrangThai(), hienThi, d.getNgayKetThucThucTe(), true, "DANG_MO".equals(hienThi), soGd,
                giaoDichRepository.soHoThamGia(d.getId()), giaoDichRepository.tongTien(d.getId()), soGd == 0, d.getMucTieu());
    }
}
