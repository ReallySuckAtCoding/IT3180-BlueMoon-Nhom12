package com.bluemoon.service.thongbao;

import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.Quyen;
import com.bluemoon.model.ThongBaoDaDoc;
import com.bluemoon.model.ThongBaoUngDung;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.model.VaiTro;
import com.bluemoon.repository.BangKeThuRepository;
import com.bluemoon.repository.ThongBaoDaDocRepository;
import com.bluemoon.repository.ThongBaoUngDungRepository;
import com.bluemoon.repository.ThongKeBangKeRepository;
import com.bluemoon.security.NguoiDungHienTai;
import com.bluemoon.service.DinhDang;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Sprint 5 – Thông báo trong ứng dụng (Phần 04, Hoàng Phúc Bảo).
 * - QUA_HAN_PHI: mỗi bảng kê đã phát hành, chưa nộp, quá hạn (từ hạn nộp + 1 ngày, D16) sinh đúng 1 thông báo
 *   (khóa "QUA_HAN:<bangKeId>"). Quét lúc khởi động, 00:05 hằng ngày và khi mở danh sách (tối đa 1 lần/phút).
 * - DOT_DONG_GOP_MOI: tạo đợt mới sinh 1 thông báo (khóa "DOT_MOI:<dotId>"), ghi cùng giao dịch tạo đợt.
 * Người nhận: ai có KHOAN_THU_XEM (Quản trị thấy tất cả). Chưa có email/SMS (ghi trong báo cáo bàn giao).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ThongBaoUngDungService {
    public static final String QUA_HAN_PHI = "QUA_HAN_PHI";
    public static final String DOT_DONG_GOP_MOI = "DOT_DONG_GOP_MOI";
    private static final DateTimeFormatter KY = DateTimeFormatter.ofPattern("MM/yyyy");

    public record ThongBaoDTO(Long id, String loai, String tieuDe, String noiDung, String lienKet, String doiTuong, Long doiTuongId,
                              LocalDateTime thoiDiemTao, boolean daDoc, Boolean conHieuLuc) {
    }

    public record DanhSachThongBao(List<ThongBaoDTO> items, int page, int size, long tongSo, int tongTrang, long soChuaDoc) {
    }

    private final ThongBaoUngDungRepository repository;
    private final ThongBaoDaDocRepository daDocRepository;
    private final ThongKeBangKeRepository thongKeBangKeRepository;
    private final BangKeThuRepository bangKeRepository;
    private volatile long lanQuetCuoi = 0;

    // ------------------------------------------------------------------ sinh thông báo

    /** Gọi trong giao dịch tạo đợt (DotDongGopService). */
    public void dotMoi(DotDongGop d) {
        String khoa = "DOT_MOI:" + d.getId();
        if (repository.existsByKhoaChongTrung(khoa)) return;
        ThongBaoUngDung t = moi(DOT_DONG_GOP_MOI, "Mở đợt đóng góp mới: " + d.getMaDot(),
                "Đợt \"" + d.getTen() + "\" nhận đóng góp tự nguyện từ " + DinhDang.ngay(d.getTuNgay()) + " đến hết "
                        + DinhDang.ngay(d.getDenNgay()) + (d.getMucTieu() == null ? "" : ", mục tiêu " + tien(d.getMucTieu()))
                        + ". Đóng góp là tự nguyện, hộ không tham gia không bị tính nợ.",
                "thong-ke-dong-gop.html?dotId=" + d.getId(), "DOT_DONG_GOP", d.getId(), khoa);
        repository.save(t);
    }

    /** Quét bảng kê quá hạn và sinh thông báo còn thiếu. Trả số thông báo mới. */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int quetQuaHan() {
        LocalDate homNay = LocalDate.now();
        int moi = 0;
        for (BangKeThu b : thongKeBangKeRepository.quaHan(TrangThaiBangKe.DA_PHAT_HANH, homNay)) {
            String khoa = "QUA_HAN:" + b.getId();
            if (repository.existsByKhoaChongTrung(khoa)) continue;
            try {
                repository.saveAndFlush(moi(QUA_HAN_PHI, "Hộ " + b.getHoDan().getMaHo() + " quá hạn phí kỳ " + b.getKy().format(KY),
                        "Hộ " + b.getHoDan().getMaHo() + " (căn " + b.getHoDan().getCanHo().getMaCanHo() + ") chưa nộp thông báo "
                                + b.getMaBangKe() + ", hạn nộp " + DinhDang.ngay(b.getHanNop()) + ", số tiền " + tien(b.getTongTien()) + ".",
                        "thong-ke-thu-phi.html?thang=" + java.time.YearMonth.from(b.getKy()), "BANG_KE_THU", b.getId(), khoa));
                moi++;
            } catch (DataIntegrityViolationException e) {
                log.debug("Thông báo {} đã được tiến trình khác tạo", khoa);
            }
        }
        lanQuetCuoi = System.currentTimeMillis();
        if (moi > 0) log.info("Sinh {} thông báo quá hạn phí", moi);
        return moi;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void quetKhiKhoiDong() {
        try { quetQuaHan(); } catch (RuntimeException e) { log.warn("Chưa quét được thông báo quá hạn lúc khởi động: {}", e.getMessage()); }
    }

    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Ho_Chi_Minh")
    public void quetHangNgay() {
        quetQuaHan();
    }

    // ------------------------------------------------------------------ đọc, đánh dấu

    @Transactional
    public DanhSachThongBao danhSach(NguoiDungHienTai nd, String loai, boolean chiChuaDoc, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw LoiNghiepVu.duLieuSai("size", "Tham số phân trang không hợp lệ (page ≥ 0, 1 ≤ size ≤ 100).");
        }
        if (System.currentTimeMillis() - lanQuetCuoi > 60_000) quetQuaHan();
        boolean tatCa = nd.vaiTro() == VaiTro.QUAN_TRI;
        Set<Quyen> q = nd.quyen();
        if (!tatCa && (q == null || q.isEmpty())) return new DanhSachThongBao(List.of(), page, size, 0, 0, 0);
        Set<Quyen> dsQuyen = tatCa ? Set.of(Quyen.KHOAN_THU_XEM) : q;
        String l = loai == null || loai.isBlank() ? null : loai.trim();
        Page<ThongBaoUngDung> p = repository.cuaNguoiDung(tatCa, dsQuyen, l, chiChuaDoc, nd.id(), PageRequest.of(page, size));
        long chuaDoc = repository.cuaNguoiDung(tatCa, dsQuyen, null, true, nd.id(), PageRequest.of(0, 1)).getTotalElements();
        List<Long> ids = p.getContent().stream().map(ThongBaoUngDung::getId).toList();
        Set<Long> daDoc = ids.isEmpty() ? Set.of() : daDocRepository.findByNguoiDungIdAndThongBaoIdIn(nd.id(), ids).stream()
                .map(ThongBaoDaDoc::getThongBaoId).collect(Collectors.toSet());
        Map<Long, BangKeThu> bangKe = bangKeRepository.findAllById(p.getContent().stream()
                        .filter(t -> QUA_HAN_PHI.equals(t.getLoai())).map(ThongBaoUngDung::getDoiTuongId).toList())
                .stream().collect(Collectors.toMap(BangKeThu::getId, Function.identity()));
        List<ThongBaoDTO> items = p.getContent().stream().map(t -> new ThongBaoDTO(t.getId(), t.getLoai(), t.getTieuDe(), t.getNoiDung(),
                t.getLienKet(), t.getDoiTuong(), t.getDoiTuongId(), t.getThoiDiemTao(), daDoc.contains(t.getId()),
                QUA_HAN_PHI.equals(t.getLoai()) ? (bangKe.containsKey(t.getDoiTuongId())
                        && bangKe.get(t.getDoiTuongId()).getTrangThai() == TrangThaiBangKe.DA_PHAT_HANH) : null)).toList();
        return new DanhSachThongBao(items, page, size, p.getTotalElements(), p.getTotalPages(), chuaDoc);
    }

    @Transactional
    public void danhDauDaDoc(NguoiDungHienTai nd, Long id) {
        ThongBaoUngDung t = repository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("thông báo"));
        if (nd.vaiTro() != VaiTro.QUAN_TRI && (nd.quyen() == null || !nd.quyen().contains(t.getQuyenNhan()))) {
            throw LoiNghiepVu.khongTimThay("thông báo");
        }
        ghiDaDoc(nd.id(), id);
    }

    @Transactional
    public int danhDauTatCa(NguoiDungHienTai nd) {
        DanhSachThongBao ds = danhSach(nd, null, true, 0, 100);
        ds.items().forEach(t -> ghiDaDoc(nd.id(), t.id()));
        return ds.items().size();
    }

    private void ghiDaDoc(Long nguoiDungId, Long thongBaoId) {
        if (daDocRepository.existsByThongBaoIdAndNguoiDungId(thongBaoId, nguoiDungId)) return;
        ThongBaoDaDoc d = new ThongBaoDaDoc();
        d.setThongBaoId(thongBaoId);
        d.setNguoiDungId(nguoiDungId);
        d.setThoiDiemDoc(LocalDateTime.now());
        daDocRepository.save(d);
    }

    private static ThongBaoUngDung moi(String loai, String tieuDe, String noiDung, String lienKet, String doiTuong, Long id, String khoa) {
        ThongBaoUngDung t = new ThongBaoUngDung();
        t.setLoai(loai);
        t.setTieuDe(tieuDe.length() > 150 ? tieuDe.substring(0, 150) : tieuDe);
        t.setNoiDung(noiDung.length() > 500 ? noiDung.substring(0, 500) : noiDung);
        t.setLienKet(lienKet);
        t.setDoiTuong(doiTuong);
        t.setDoiTuongId(id);
        t.setKhoaChongTrung(khoa);
        t.setQuyenNhan(Quyen.KHOAN_THU_XEM);
        t.setThoiDiemTao(LocalDateTime.now());
        return t;
    }

    static String tien(BigDecimal v) {
        return NumberFormat.getInstance(Locale.forLanguageTag("vi-VN")).format(v) + " đ";
    }
}
