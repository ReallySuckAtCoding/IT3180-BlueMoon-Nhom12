package com.bluemoon.service.thongke;

import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.service.DinhDang;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.DongPhaiThu;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.GiaoDichThuPhi;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.PhanBoThuPhi;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.BangKeThuRepository;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import com.bluemoon.repository.GiaoDichThuPhiRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.PhanBoThuPhiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Sprint 4 – Part-03 (Hoàng Phúc Bảo).
 * BM-US-018 Thống kê phí bắt buộc (AC-018A…C, QD-14):
 *  - Phải thu = tổng bảng kê đã phát hành đến T (không tính dự thảo); đã thu = tổng phân bổ của giao dịch ghi đến T;
 *    còn thiếu = phải thu − đã thu; tỷ lệ theo tiền = đã thu / phải thu × 100 (2 số lẻ, HALF_UP); phải thu = 0 → Không áp dụng.
 *  - Quá hạn: còn thiếu > 0 và ngày đối chiếu (ngày của T) sau hạn nộp: ngày D chưa quá hạn, từ D+1 quá hạn (AC-018B).
 *  - Đóng góp tự nguyện không bao giờ vào danh sách nợ.
 * BM-US-019 Thống kê đóng góp tự nguyện (AC-019A…C, QD-11):
 *  - Tổng tiền = tổng số thực nhận; số hộ = số hộ KHÁC NHAU có giao dịch; hộ đóng nhiều lần đếm 1 (AC-019B).
 *  - Không có cột nợ/phạt; tỷ lệ tham gia ghi rõ mẫu số = số hộ đang hiệu lực tại T (AC-019C).
 */
@Service
@RequiredArgsConstructor
public class ThongKeService {
    private static final BigDecimal TRAM = new BigDecimal("100");

    private final BangKeThuRepository bangKeRepository;
    private final GiaoDichThuPhiRepository giaoDichThuPhiRepository;
    private final PhanBoThuPhiRepository phanBoRepository;
    private final DotDongGopRepository dotRepository;
    private final GiaoDichDongGopRepository giaoDichDongGopRepository;
    private final HoDanRepository hoDanRepository;

    // ======================== BM-US-018 ========================

    public record DongHo(Long bangKeId, String maBangKe, Long hoDanId, String maHo, String maCanHo, String tenChuHo,
                        LocalDate hanNop, BigDecimal phaiThu, BigDecimal daThu, BigDecimal conThieu, String trangThai,
                        long soNgayQuaHan, LocalDateTime thoiDiemThu) {
    }

    public record DongLoaiPhi(String maLoaiPhi, String tenLoaiPhi, BigDecimal phaiThu, BigDecimal daThu, BigDecimal conThieu) {
    }

    public record ThongKePhi(String thang, LocalDateTime thoiDiemChot, LocalDate ngayDoiChieu,
                             BigDecimal phaiThu, BigDecimal daThu, BigDecimal conThieu, BigDecimal tyLeTheoTien, String ghiChuTyLe,
                             int soHoPhatHanh, int soHoDaNop, int soHoChuaNop, int soHoQuaHan,
                             List<DongLoaiPhi> theoLoaiPhi, List<DongHo> hoQuaHan, List<DongHo> chiTiet) {
    }

    @Transactional(readOnly = true)
    public ThongKePhi thongKePhi(String thangChuoi, String ngayChot) {
        YearMonth thang = MocChot.thang(thangChuoi, true);
        LocalDateTime t = MocChot.chot(ngayChot);
        LocalDate ngayDoiChieu = t.toLocalDate();
        LocalDate ky = thang.atDay(1);

        List<BangKeThu> dsBangKe = bangKeRepository.theoKy(ky).stream()
                .filter(b -> b.getTrangThai() != TrangThaiBangKe.DU_THAO)
                .filter(b -> b.getThoiDiemPhatHanh() != null && !b.getThoiDiemPhatHanh().isAfter(t))
                .toList();
        // giao dịch của kỳ, chỉ lấy giao dịch ghi đến T (AC-018A)
        Map<Long, GiaoDichThuPhi> gdTheoBangKe = new HashMap<>();
        giaoDichThuPhiRepository.theoKy(ky).stream()
                .filter(g -> !g.getThoiDiemThu().isAfter(t))
                .forEach(g -> gdTheoBangKe.put(g.getBangKe().getId(), g));
        Map<Long, BigDecimal> daThuTheoDong = new HashMap<>();
        for (PhanBoThuPhi pb : phanBoRepository.theoKy(ky)) {
            if (pb.getGiaoDich().getThoiDiemThu().isAfter(t)) continue;
            daThuTheoDong.merge(pb.getDongPhaiThu().getId(), pb.getSoTien(), BigDecimal::add);
        }

        BigDecimal phaiThu = BigDecimal.ZERO, daThu = BigDecimal.ZERO;
        Map<String, BigDecimal[]> theoLoai = new LinkedHashMap<>();
        Map<String, String> tenLoai = new HashMap<>();
        List<DongHo> chiTiet = new ArrayList<>();
        int daNop = 0, quaHan = 0;
        for (BangKeThu b : dsBangKe) {
            BigDecimal daThuHo = BigDecimal.ZERO;
            for (DongPhaiThu d : b.getDong()) {
                BigDecimal daThuDong = daThuTheoDong.getOrDefault(d.getId(), BigDecimal.ZERO);
                daThuHo = daThuHo.add(daThuDong);
                String ma = d.getLoaiPhi().getMa();
                tenLoai.put(ma, d.getLoaiPhi().getTen());
                BigDecimal[] a = theoLoai.computeIfAbsent(ma, k -> new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
                a[0] = a[0].add(d.getSoTien());
                a[1] = a[1].add(daThuDong);
            }
            BigDecimal conThieu = b.getTongTien().subtract(daThuHo);
            boolean laQuaHan = conThieu.signum() > 0 && b.getHanNop() != null && ngayDoiChieu.isAfter(b.getHanNop());
            String tt = conThieu.signum() <= 0 ? "DA_NOP" : laQuaHan ? "QUA_HAN" : "CHUA_NOP";
            if (conThieu.signum() <= 0) daNop++;
            if (laQuaHan) quaHan++;
            GiaoDichThuPhi g = gdTheoBangKe.get(b.getId());
            HoDan h = b.getHoDan();
            chiTiet.add(new DongHo(b.getId(), b.getMaBangKe(), h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(),
                    b.getHanNop(), b.getTongTien(), daThuHo, conThieu, tt,
                    laQuaHan ? ChronoUnit.DAYS.between(b.getHanNop(), ngayDoiChieu) : 0, g == null ? null : g.getThoiDiemThu()));
            phaiThu = phaiThu.add(b.getTongTien());
            daThu = daThu.add(daThuHo);
        }
        List<DongLoaiPhi> dsLoai = theoLoai.entrySet().stream()
                .map(e -> new DongLoaiPhi(e.getKey(), tenLoai.get(e.getKey()), e.getValue()[0], e.getValue()[1], e.getValue()[0].subtract(e.getValue()[1])))
                .toList();
        List<DongHo> dsQuaHan = chiTiet.stream().filter(d -> "QUA_HAN".equals(d.trangThai()))
                .sorted(Comparator.comparingLong(DongHo::soNgayQuaHan).reversed().thenComparing(DongHo::maHo)).toList();
        BigDecimal tyLe = tyLe(daThu, phaiThu);
        return new ThongKePhi(thang.toString(), t, ngayDoiChieu, phaiThu, daThu, phaiThu.subtract(daThu), tyLe,
                tyLe == null ? "Không áp dụng (tổng phải thu bằng 0)" : "Tỷ lệ theo tiền = đã thu / phải thu × 100%",
                chiTiet.size(), daNop, chiTiet.size() - daNop, quaHan, dsLoai, dsQuaHan, chiTiet);
    }

    /** AC-018C: không chia cho 0; HALF_UP 2 chữ số. */
    static BigDecimal tyLe(BigDecimal tu, BigDecimal mau) {
        if (mau == null || mau.signum() == 0) return null;
        return tu.multiply(TRAM).divide(mau, 2, RoundingMode.HALF_UP);
    }

    // ======================== BM-US-019 ========================

    public record DongDot(Long dotId, String maDot, String ten, LocalDate tuNgay, LocalDate denNgay, String trangThai,
                          long soGiaoDich, long soHoThamGia, BigDecimal tongTien) {
    }

    public record DongHoDongGop(Long hoDanId, String maHo, String maCanHo, String tenChuHo, long soLan, BigDecimal tongTien,
                                LocalDateTime lanCuoi) {
    }

    public record ThongKeDongGop(LocalDateTime thoiDiemChot, Long dotId, String maDot, String tenDot, String trangThaiDot,
                                 long soGiaoDich, long soHoThamGia, BigDecimal tongTien,
                                 long soHoXet, BigDecimal tyLeThamGia, String ghiChuMauSo,
                                 List<DongDot> theoDot, List<DongHoDongGop> hoThamGia) {
    }

    @Transactional(readOnly = true)
    public ThongKeDongGop thongKeDongGop(Long dotId, String ngayChot) {
        LocalDateTime t = MocChot.chot(ngayChot);
        DotDongGop dot = dotId == null ? null : dotRepository.findById(dotId).orElseThrow(() -> LoiNghiepVu.khongTimThay("đợt đóng góp"));
        List<GiaoDichDongGop> dsGd = giaoDichDongGopRepository.findAll().stream()
                .filter(g -> !g.getThoiDiemNop().isAfter(t))
                .filter(g -> dot == null || g.getDotDongGop().getId().equals(dot.getId()))
                .toList();
        // Tổng hợp theo đợt (mọi đợt, kể cả chưa có giao dịch, khi không lọc đợt)
        Map<Long, long[]> demTheoDot = new HashMap<>();
        Map<Long, BigDecimal> tienTheoDot = new HashMap<>();
        Map<Long, java.util.Set<Long>> hoTheoDot = new HashMap<>();
        for (GiaoDichDongGop g : dsGd) {
            Long id = g.getDotDongGop().getId();
            demTheoDot.computeIfAbsent(id, k -> new long[1])[0]++;
            tienTheoDot.merge(id, g.getSoTien(), BigDecimal::add);
            hoTheoDot.computeIfAbsent(id, k -> new java.util.HashSet<>()).add(g.getHoDan().getId());
        }
        List<DotDongGop> dsDot = dot != null ? List.of(dot)
                : dotRepository.findAll().stream().filter(d -> !d.getTuNgay().isAfter(t.toLocalDate()))
                .sorted(Comparator.comparing(DotDongGop::getTuNgay).reversed()).toList();
        List<DongDot> theoDot = dsDot.stream().map(d -> new DongDot(d.getId(), d.getMaDot(), d.getTen(), d.getTuNgay(), d.getDenNgay(),
                d.getTrangThai().name(), demTheoDot.getOrDefault(d.getId(), new long[1])[0],
                hoTheoDot.getOrDefault(d.getId(), java.util.Set.of()).size(),
                tienTheoDot.getOrDefault(d.getId(), BigDecimal.ZERO))).toList();
        // Theo hộ (AC-019B): đếm hộ một lần, cộng đủ giao dịch
        Map<Long, Object[]> theoHo = new LinkedHashMap<>();
        for (GiaoDichDongGop g : dsGd) {
            HoDan h = g.getHoDan();
            Object[] a = theoHo.computeIfAbsent(h.getId(), k -> new Object[]{h, 0L, BigDecimal.ZERO, g.getThoiDiemNop()});
            a[1] = (Long) a[1] + 1;
            a[2] = ((BigDecimal) a[2]).add(g.getSoTien());
            if (g.getThoiDiemNop().isAfter((LocalDateTime) a[3])) a[3] = g.getThoiDiemNop();
        }
        List<DongHoDongGop> hoThamGia = theoHo.values().stream().map(a -> {
            HoDan h = (HoDan) a[0];
            return new DongHoDongGop(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(), (Long) a[1], (BigDecimal) a[2], (LocalDateTime) a[3]);
        }).sorted(Comparator.comparing(DongHoDongGop::maHo)).toList();
        BigDecimal tong = dsGd.stream().map(GiaoDichDongGop::getSoTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        LocalDate ngayT = t.toLocalDate();
        long soHoXet = hoDanRepository.findAll().stream()
                .filter(h -> !h.getNgayBatDau().isAfter(ngayT))
                .filter(h -> h.getTrangThai() == TrangThaiHieuLuc.HIEU_LUC || (h.getNgayNgung() != null && h.getNgayNgung().isAfter(ngayT)))
                .count();
        BigDecimal tyLeThamGia = tyLe(BigDecimal.valueOf(hoThamGia.size()), BigDecimal.valueOf(soHoXet));
        return new ThongKeDongGop(t, dot == null ? null : dot.getId(), dot == null ? null : dot.getMaDot(),
                dot == null ? "Tất cả đợt" : dot.getTen(), dot == null ? null : dot.getTrangThai().name(),
                dsGd.size(), hoThamGia.size(), tong, soHoXet, tyLeThamGia,
                "Mẫu số tỷ lệ tham gia = " + soHoXet + " hộ đang hiệu lực tại ngày " + DinhDang.ngay(ngayT) + "; hộ chưa đóng góp không bị tính nợ hoặc phạt.",
                theoDot, hoThamGia);
    }
}
