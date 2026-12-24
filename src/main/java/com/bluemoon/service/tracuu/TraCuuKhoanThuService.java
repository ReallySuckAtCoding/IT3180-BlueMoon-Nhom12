package com.bluemoon.service.tracuu;

import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.DongPhaiThu;
import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.GiaoDichThuPhi;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.PhanBoThuPhi;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.repository.BangKeThuRepository;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import com.bluemoon.repository.GiaoDichThuPhiRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.LoaiPhiRepository;
import com.bluemoon.repository.PhanBoThuPhiRepository;
import com.bluemoon.repository.PhieuThuRepository;
import com.bluemoon.repository.TimHoTheoTuKhoaRepository;
import com.bluemoon.repository.TimKiemLike;
import com.bluemoon.service.thongke.MocChot;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sprint 4 – Part-02 (Nguyễn Gia Bảo). BM-US-017 Tra cứu khoản thu và lịch sử (MH-08, AC-017A…C, QD-13).
 * - Tìm theo hộ (mã hộ/căn/chủ hộ hoặc hoDanId), loại (bắt buộc/tự nguyện), kỳ, đợt, loại phí.
 * - AC-017A: lọc kỳ → chỉ khoản bắt buộc của kỳ; lọc đợt → chỉ đóng góp của đợt; mỗi dòng ghi rõ loại.
 * - AC-017B: không có kết quả → danh sách rỗng + thông báo; không trả số liệu của hộ khác/bộ lọc cũ (stateless).
 * - AC-017C: dòng có số phiếu → mở MH-07 xem/in lại phiếu cũ (GET /phieu-thu/{soPhieu}), không tạo lần thu mới.
 * Bảng kê dự thảo không phải khoản phải thu chính thức nên không hiện (QD-08).
 */
@Service
@RequiredArgsConstructor
public class TraCuuKhoanThuService {
    private static final DateTimeFormatter HIEN_THI_KY = DateTimeFormatter.ofPattern("MM/yyyy");

    private final HoDanRepository hoDanRepository;
    private final BangKeThuRepository bangKeRepository;
    private final GiaoDichThuPhiRepository giaoDichThuPhiRepository;
    private final PhanBoThuPhiRepository phanBoRepository;
    private final GiaoDichDongGopRepository giaoDichDongGopRepository;
    private final PhieuThuRepository phieuThuRepository;
    private final DotDongGopRepository dotRepository;
    private final LoaiPhiRepository loaiPhiRepository;
    private final TimHoTheoTuKhoaRepository timHoRepository;

    public record DongTraCuu(String loai, String tenLoai, Long hoDanId, String maHo, String maCanHo, String tenChuHo,
                             String ky, String maDot, String noiDung, String maChungTu, Long bangKeId,
                             BigDecimal phaiThu, BigDecimal daThu, BigDecimal conThieu, LocalDate hanNop, String trangThai,
                             String soPhieu, LocalDateTime thoiDiemGiaoDich, LocalDate ngaySapXep) {
    }

    public record KetQuaTraCuu(List<DongTraCuu> items, int page, int size, long tongSo, int tongTrang,
                               BigDecimal tongPhaiThu, BigDecimal tongDaThu, BigDecimal tongConThieu, BigDecimal tongTuNguyen,
                               Map<String, String> boLoc, String thongBao) {
    }

    /** Bộ lọc tra cứu; loai = BAT_BUOC | TU_NGUYEN | null (tất cả). */
    public record BoLoc(String tuKhoa, Long hoDanId, String loai, String thang, Long dotId, Long loaiPhiId) {
    }

    @Transactional(readOnly = true)
    public KetQuaTraCuu traCuu(BoLoc loc, int page, int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new LoiNghiepVu(org.springframework.http.HttpStatus.BAD_REQUEST, "DU_LIEU_KHONG_HOP_LE",
                    "Tham số phân trang không hợp lệ (page ≥ 0, 1 ≤ size ≤ 100).");
        }
        List<DongTraCuu> tatCa = timTatCa(loc);
        int tu = Math.min(page * size, tatCa.size());
        List<DongTraCuu> trang = tatCa.subList(tu, Math.min(tu + size, tatCa.size()));
        BigDecimal phaiThu = BigDecimal.ZERO, daThu = BigDecimal.ZERO, tuNguyen = BigDecimal.ZERO;
        for (DongTraCuu d : tatCa) {
            if ("BAT_BUOC".equals(d.loai())) { phaiThu = phaiThu.add(d.phaiThu()); daThu = daThu.add(d.daThu()); }
            else tuNguyen = tuNguyen.add(d.daThu());
        }
        return new KetQuaTraCuu(new ArrayList<>(trang), page, size, tatCa.size(), (int) Math.ceil(tatCa.size() / (double) size),
                phaiThu, daThu, phaiThu.subtract(daThu), tuNguyen, moTaBoLoc(loc),
                tatCa.isEmpty() ? "Không tìm thấy khoản thu nào phù hợp bộ lọc. Kiểm tra lại mã hộ, kỳ hoặc đợt." : null);
    }

    /** Toàn bộ dòng theo bộ lọc, đã sắp xếp (dùng cho màn hình và cho xuất XLSX US-020). */
    @Transactional(readOnly = true)
    public List<DongTraCuu> timTatCa(BoLoc loc) {
        String loai = loc.loai() == null || loc.loai().isBlank() ? null : loc.loai().trim().toUpperCase();
        if (loai != null && !loai.equals("BAT_BUOC") && !loai.equals("TU_NGUYEN")) {
            throw LoiNghiepVu.duLieuSai("loai", "Loại khoản thu phải là BAT_BUOC hoặc TU_NGUYEN.");
        }
        YearMonth thang = MocChot.thang(loc.thang(), false);
        if (loc.dotId() != null && !dotRepository.existsById(loc.dotId())) throw LoiNghiepVu.khongTimThay("đợt đóng góp");
        if (loc.loaiPhiId() != null && !loaiPhiRepository.existsById(loc.loaiPhiId())) throw LoiNghiepVu.khongTimThay("loại phí");
        Set<Long> hoIds = hoPhuHop(loc);
        List<DongTraCuu> kq = new ArrayList<>();
        // Lọc kỳ hoặc loại phí chỉ áp cho bắt buộc; lọc đợt chỉ áp cho tự nguyện (AC-017A)
        boolean layBatBuoc = (loai == null || loai.equals("BAT_BUOC")) && loc.dotId() == null;
        boolean layTuNguyen = (loai == null || loai.equals("TU_NGUYEN")) && thang == null && loc.loaiPhiId() == null;
        if (hoIds != null && hoIds.isEmpty()) return kq;
        if (layBatBuoc) kq.addAll(batBuoc(hoIds, thang, loc.loaiPhiId()));
        if (layTuNguyen) kq.addAll(tuNguyen(hoIds, loc.dotId()));
        kq.sort(Comparator.comparing(DongTraCuu::ngaySapXep).reversed().thenComparing(DongTraCuu::maHo).thenComparing(DongTraCuu::loai));
        return kq;
    }

    /** null = không lọc theo hộ; tập rỗng = từ khóa không khớp hộ nào (AC-017B). */
    private Set<Long> hoPhuHop(BoLoc loc) {
        if (loc.hoDanId() != null) {
            if (!hoDanRepository.existsById(loc.hoDanId())) return Set.of();
            return Set.of(loc.hoDanId());
        }
        if (loc.tuKhoa() == null || loc.tuKhoa().isBlank()) return null;
        // LG-25 (Sprint 5): thoát % và _ để "%" không khớp toàn bộ hộ
        return timHoRepository.tim(TimKiemLike.thoat(loc.tuKhoa())).stream().map(HoDan::getId).collect(Collectors.toSet());
    }

    private List<DongTraCuu> batBuoc(Set<Long> hoIds, YearMonth thang, Long loaiPhiId) {
        List<DongTraCuu> kq = new ArrayList<>();
        List<BangKeThu> ds = bangKeRepository.findAll().stream()
                .filter(b -> b.getTrangThai() != TrangThaiBangKe.DU_THAO)
                .filter(b -> thang == null || b.getKy().equals(thang.atDay(1)))
                .filter(b -> hoIds == null || hoIds.contains(b.getHoDan().getId()))
                .toList();
        for (BangKeThu b : ds) {
            GiaoDichThuPhi g = giaoDichThuPhiRepository.findByBangKeId(b.getId()).orElse(null);
            Map<Long, BigDecimal> daThuDong = new LinkedHashMap<>();
            if (g != null) {
                for (PhanBoThuPhi pb : phanBoRepository.findByGiaoDichIdOrderById(g.getId())) {
                    daThuDong.merge(pb.getDongPhaiThu().getId(), pb.getSoTien(), BigDecimal::add);
                }
            }
            BigDecimal phaiThu = BigDecimal.ZERO, daThu = BigDecimal.ZERO;
            String noiDung = "Bảng kê phí tháng " + b.getKy().format(HIEN_THI_KY);
            boolean coDong = loaiPhiId == null;
            for (DongPhaiThu d : b.getDong()) {
                if (loaiPhiId != null && !d.getLoaiPhi().getId().equals(loaiPhiId)) continue;
                coDong = true;
                phaiThu = phaiThu.add(d.getSoTien());
                daThu = daThu.add(daThuDong.getOrDefault(d.getId(), BigDecimal.ZERO));
                if (loaiPhiId != null) noiDung = d.getLoaiPhi().getTen() + " tháng " + b.getKy().format(HIEN_THI_KY);
            }
            if (!coDong) continue;
            BigDecimal conThieu = phaiThu.subtract(daThu);
            String tt = conThieu.signum() <= 0 ? "DA_NOP"
                    : b.getHanNop() != null && LocalDate.now().isAfter(b.getHanNop()) ? "QUA_HAN" : "CHUA_NOP";
            String soPhieu = g == null ? null : phieuThuRepository.findByGiaoDichThuPhiId(g.getId()).map(PhieuThu::getSoPhieu).orElse(null);
            HoDan h = b.getHoDan();
            kq.add(new DongTraCuu("BAT_BUOC", "Phí bắt buộc", h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(),
                    YearMonth.from(b.getKy()).toString(), null, noiDung, b.getMaBangKe(), b.getId(), phaiThu, daThu, conThieu,
                    b.getHanNop(), tt, soPhieu, g == null ? null : g.getThoiDiemThu(), b.getKy()));
        }
        return kq;
    }

    private List<DongTraCuu> tuNguyen(Set<Long> hoIds, Long dotId) {
        List<DongTraCuu> kq = new ArrayList<>();
        for (GiaoDichDongGop g : giaoDichDongGopRepository.findAll()) {
            if (dotId != null && !g.getDotDongGop().getId().equals(dotId)) continue;
            if (hoIds != null && !hoIds.contains(g.getHoDan().getId())) continue;
            HoDan h = g.getHoDan();
            String soPhieu = phieuThuRepository.findByGiaoDichDongGopId(g.getId()).map(PhieuThu::getSoPhieu).orElse(null);
            // Tự nguyện: không có "phải thu"/"còn thiếu" (QD-11, AC-016B)
            kq.add(new DongTraCuu("TU_NGUYEN", "Đóng góp tự nguyện", h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(),
                    null, g.getDotDongGop().getMaDot(), "Đóng góp: " + g.getDotDongGop().getTen(), g.getDotDongGop().getMaDot(), null,
                    null, g.getSoTien(), null, null, "DA_DONG_GOP", soPhieu, g.getThoiDiemNop(), g.getThoiDiemNop().toLocalDate()));
        }
        return kq;
    }

    public Map<String, String> moTaBoLoc(BoLoc loc) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("Từ khóa hộ", loc.tuKhoa() == null || loc.tuKhoa().isBlank() ? "Tất cả" : loc.tuKhoa().trim());
        if (loc.hoDanId() != null) m.put("Hộ", hoDanRepository.findById(loc.hoDanId()).map(HoDan::getMaHo).orElse("#" + loc.hoDanId()));
        m.put("Loại", loc.loai() == null || loc.loai().isBlank() ? "Tất cả" : "BAT_BUOC".equalsIgnoreCase(loc.loai()) ? "Phí bắt buộc" : "Đóng góp tự nguyện");
        m.put("Kỳ", loc.thang() == null || loc.thang().isBlank() ? "Tất cả" : loc.thang());
        m.put("Đợt", loc.dotId() == null ? "Tất cả" : dotRepository.findById(loc.dotId()).map(d -> d.getMaDot() + " – " + d.getTen()).orElse("#" + loc.dotId()));
        m.put("Loại phí", loc.loaiPhiId() == null ? "Tất cả" : loaiPhiRepository.findById(loc.loaiPhiId()).map(l -> l.getTen()).orElse("#" + loc.loaiPhiId()));
        return m;
    }
}
