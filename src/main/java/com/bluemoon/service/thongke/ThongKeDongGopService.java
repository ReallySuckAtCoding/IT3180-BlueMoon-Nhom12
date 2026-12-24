package com.bluemoon.service.thongke;

import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.CanHo;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiDotDongGop;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.CanHoRepository;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.PhieuThuRepository;
import com.bluemoon.service.DinhDang;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Sprint 5 – MH-10 mở rộng (Phần 04, Hoàng Phúc Bảo): mục tiêu tiền từng đợt, tổng thực nhận, % hoàn thành,
 * hộ chưa đóng góp (KHÔNG phải nợ), chuỗi theo ngày và so sánh các đợt, lọc khoảng ngày / tòa / tầng,
 * chi tiết giao dịch của một hộ (kèm số phiếu để in lại biên nhận MH-07).
 * Không thay đổi API cũ GET /thong-ke/dong-gop (US-019) để giữ tương thích Postman/giao diện Sprint 4.
 */
@Service
@RequiredArgsConstructor
public class ThongKeDongGopService {
    private static final BigDecimal TRAM = BigDecimal.valueOf(100);
    public static final String GHI_CHU_KHONG_NO = "Không phải nợ – đóng góp là tự nguyện";

    private final DotDongGopRepository dotRepository;
    private final GiaoDichDongGopRepository giaoDichRepository;
    private final HoDanRepository hoDanRepository;
    private final CanHoRepository canHoRepository;
    private final PhieuThuRepository phieuThuRepository;

    public record BoLoc(Long dotId, LocalDate tuNgay, LocalDate denNgay, String toaNha, Integer tang) {
    }

    public record DongDot(Long dotId, String maDot, String ten, LocalDate tuNgay, LocalDate denNgay, String trangThaiHienThi,
                          BigDecimal mucTieu, BigDecimal tongThucNhan, BigDecimal phanTramHoanThanh, BigDecimal conThieuSoVoiMucTieu,
                          long soGiaoDich, long soHoThamGia) {
    }

    public record DiemNgay(LocalDate ngay, BigDecimal soTien, long soGiaoDich, BigDecimal luyKe) {
    }

    public record HoThamGia(Long hoDanId, String maHo, String maCanHo, String toaNha, Integer tang, String tenChuHo,
                            long soLan, BigDecimal tongTien, LocalDateTime lanCuoi) {
    }

    public record HoChuaDongGop(Long hoDanId, String maHo, String maCanHo, String toaNha, Integer tang, String tenChuHo, String ghiChu) {
    }

    public record KetQua(Map<String, String> boLoc, List<String> danhSachToaNha, List<Integer> danhSachTang,
                         BigDecimal tongMucTieu, BigDecimal tongThucNhan, BigDecimal phanTramHoanThanh, long soGiaoDich, long soHoThamGia,
                         List<DongDot> theoDot, String kieuBieuDo, List<DiemNgay> theoNgay, List<HoThamGia> hoThamGia,
                         List<HoChuaDongGop> hoChuaDongGop, String ghiChuHoChuaDongGop, boolean rong, String thongBaoRong) {
    }

    public record GiaoDichHo(Long id, LocalDateTime thoiDiemNop, Long dotId, String maDot, String tenDot, BigDecimal soTien,
                             String hinhThuc, String nguoiNop, String ghiChu, String soPhieu) {
    }

    public record ChiTietHo(Long hoDanId, String maHo, String maCanHo, String tenChuHo, Long dotId, String tenDot,
                            BigDecimal tongTien, List<GiaoDichHo> giaoDich, String ghiChu) {
    }

    @Transactional(readOnly = true)
    public KetQua thongKe(BoLoc loc) {
        LocalDate homNay = LocalDate.now();
        if (loc.tuNgay() != null && loc.denNgay() != null && loc.denNgay().isBefore(loc.tuNgay())) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Đến ngày không được trước từ ngày.");
        }
        if (loc.tang() != null && (loc.tang() < -5 || loc.tang() > 200)) {
            throw LoiNghiepVu.duLieuSai("tang", "Tầng không hợp lệ.");
        }
        DotDongGop dotChon = loc.dotId() == null ? null
                : dotRepository.findById(loc.dotId()).orElseThrow(() -> LoiNghiepVu.khongTimThay("đợt đóng góp"));
        String toa = loc.toaNha() == null || loc.toaNha().isBlank() ? null : loc.toaNha().trim();

        List<DotDongGop> dsDot = dotChon != null ? List.of(dotChon) : dotRepository.findAll().stream()
                .filter(d -> (loc.denNgay() == null || !d.getTuNgay().isAfter(loc.denNgay()))
                        && (loc.tuNgay() == null || !d.getDenNgay().isBefore(loc.tuNgay())))
                .sorted(Comparator.comparing(DotDongGop::getTuNgay).thenComparing(DotDongGop::getId)).toList();
        Set<Long> idDot = dsDot.stream().map(DotDongGop::getId).collect(Collectors.toSet());

        List<GiaoDichDongGop> dsGd = giaoDichRepository.findAll().stream()
                .filter(g -> idDot.contains(g.getDotDongGop().getId()))
                .filter(g -> loc.tuNgay() == null || !g.getThoiDiemNop().toLocalDate().isBefore(loc.tuNgay()))
                .filter(g -> loc.denNgay() == null || !g.getThoiDiemNop().toLocalDate().isAfter(loc.denNgay()))
                .filter(g -> khopCan(g.getHoDan().getCanHo(), toa, loc.tang()))
                .sorted(Comparator.comparing(GiaoDichDongGop::getThoiDiemNop))
                .toList();

        // Theo đợt: mục tiêu, thực nhận, % hoàn thành
        List<DongDot> theoDot = new ArrayList<>();
        BigDecimal tongMucTieu = BigDecimal.ZERO, tongThucNhanCoMucTieu = BigDecimal.ZERO;
        boolean coMucTieu = false;
        for (DotDongGop d : dsDot) {
            List<GiaoDichDongGop> g = dsGd.stream().filter(x -> x.getDotDongGop().getId().equals(d.getId())).toList();
            BigDecimal tong = tong(g);
            BigDecimal pt = phanTram(tong, d.getMucTieu());
            if (d.getMucTieu() != null) {
                coMucTieu = true;
                tongMucTieu = tongMucTieu.add(d.getMucTieu());
                tongThucNhanCoMucTieu = tongThucNhanCoMucTieu.add(tong);
            }
            theoDot.add(new DongDot(d.getId(), d.getMaDot(), d.getTen(), d.getTuNgay(), d.getDenNgay(), trangThai(d, homNay), d.getMucTieu(),
                    tong, pt, d.getMucTieu() == null ? null : d.getMucTieu().subtract(tong).max(BigDecimal.ZERO), g.size(),
                    g.stream().map(x -> x.getHoDan().getId()).distinct().count()));
        }

        // Theo ngày (một đợt) hoặc so sánh đợt (nhiều đợt)
        List<DiemNgay> theoNgay = new ArrayList<>();
        BigDecimal luyKe = BigDecimal.ZERO;
        for (Map.Entry<LocalDate, List<GiaoDichDongGop>> e : dsGd.stream()
                .collect(Collectors.groupingBy(g -> g.getThoiDiemNop().toLocalDate(), TreeMap::new, Collectors.toList())).entrySet()) {
            BigDecimal t = tong(e.getValue());
            luyKe = luyKe.add(t);
            theoNgay.add(new DiemNgay(e.getKey(), t, e.getValue().size(), luyKe));
        }

        // Hộ tham gia
        Map<Long, List<GiaoDichDongGop>> theoHo = dsGd.stream().collect(Collectors.groupingBy(g -> g.getHoDan().getId()));
        List<HoThamGia> hoThamGia = theoHo.values().stream().map(ds -> {
            HoDan h = ds.get(0).getHoDan();
            CanHo c = h.getCanHo();
            return new HoThamGia(h.getId(), h.getMaHo(), c.getMaCanHo(), c.getToaNha(), c.getTang(), h.getTenChuHo(), ds.size(), tong(ds),
                    ds.stream().map(GiaoDichDongGop::getThoiDiemNop).max(Comparator.naturalOrder()).orElse(null));
        }).sorted(Comparator.comparing(HoThamGia::maHo)).toList();

        // Hộ chưa đóng góp: chỉ khi chọn một đợt; xét hộ cư trú tại ngày cuối của đợt (hoặc hôm nay nếu đợt chưa kết thúc)
        List<HoChuaDongGop> chuaDong = List.of();
        String ghiChuChua;
        if (dotChon != null) {
            LocalDate mocXet = dotChon.getDenNgay().isBefore(homNay) ? dotChon.getDenNgay() : homNay;
            if (mocXet.isBefore(dotChon.getTuNgay())) mocXet = dotChon.getTuNgay();
            LocalDate moc = mocXet;
            Set<Long> daDong = giaoDichRepository.findAll().stream().filter(g -> g.getDotDongGop().getId().equals(dotChon.getId()))
                    .map(g -> g.getHoDan().getId()).collect(Collectors.toSet());
            chuaDong = hoDanRepository.findAll().stream()
                    .filter(h -> !h.getNgayBatDau().isAfter(moc) && (h.getNgayNgung() == null || h.getNgayNgung().isAfter(moc)))
                    .filter(h -> !daDong.contains(h.getId()))
                    .filter(h -> khopCan(h.getCanHo(), toa, loc.tang()))
                    .sorted(Comparator.comparing(HoDan::getMaHo))
                    .map(h -> new HoChuaDongGop(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getCanHo().getToaNha(),
                            h.getCanHo().getTang(), h.getTenChuHo(), GHI_CHU_KHONG_NO)).toList();
            ghiChuChua = "Hộ cư trú tại " + DinhDang.ngay(moc) + " chưa có giao dịch trong đợt (tính cả ngoài khoảng ngày đang lọc). "
                    + "Đây không phải nợ vì đóng góp là tự nguyện.";
        } else {
            ghiChuChua = "Chọn một đợt để xem danh sách hộ chưa đóng góp (không phải nợ).";
        }

        BigDecimal tongThucNhan = tong(dsGd);
        boolean rong = dsGd.isEmpty();
        String thongBaoRong = !rong ? null : dotChon != null
                ? "Đợt " + dotChon.getMaDot() + " chưa có giao dịch nào" + (loc.tuNgay() != null || loc.denNgay() != null || toa != null || loc.tang() != null ? " theo bộ lọc này" : "")
                  + ". Khi thu ngân ghi nhận đóng góp ở màn hình Ghi nhận đóng góp, số liệu sẽ hiện ở đây. Hộ chưa đóng góp không bị coi là nợ."
                : "Chưa có giao dịch đóng góp nào theo bộ lọc. Thử bỏ bớt điều kiện lọc hoặc chọn đợt khác.";

        Map<String, String> boLoc = new LinkedHashMap<>();
        boLoc.put("Đợt", dotChon == null ? "Tất cả đợt" : dotChon.getMaDot() + " – " + dotChon.getTen());
        boLoc.put("Từ ngày", loc.tuNgay() == null ? "—" : DinhDang.ngay(loc.tuNgay()));
        boLoc.put("Đến ngày", loc.denNgay() == null ? "—" : DinhDang.ngay(loc.denNgay()));
        boLoc.put("Tòa nhà", toa == null ? "Tất cả" : toa);
        boLoc.put("Tầng", loc.tang() == null ? "Tất cả" : String.valueOf(loc.tang()));

        List<CanHo> dsCan = canHoRepository.findAll();
        return new KetQua(boLoc,
                dsCan.stream().map(CanHo::getToaNha).filter(Objects::nonNull).distinct().sorted().toList(),
                // Danh sách tầng theo tòa đang chọn (chọn tòa trước rồi mới chọn tầng)
                dsCan.stream().filter(c -> toa == null || toa.equalsIgnoreCase(c.getToaNha()))
                        .map(CanHo::getTang).filter(Objects::nonNull).distinct().sorted().toList(),
                coMucTieu ? tongMucTieu : null, tongThucNhan, coMucTieu ? phanTram(tongThucNhanCoMucTieu, tongMucTieu) : null,
                dsGd.size(), theoHo.size(), theoDot, dotChon != null ? "THEO_NGAY" : "SO_SANH_DOT", theoNgay, hoThamGia,
                chuaDong, ghiChuChua, rong, thongBaoRong);
    }

    @Transactional(readOnly = true)
    public ChiTietHo chiTietHo(Long hoDanId, Long dotId) {
        HoDan h = hoDanRepository.findById(hoDanId).orElseThrow(() -> LoiNghiepVu.khongTimThay("hộ dân"));
        DotDongGop d = dotId == null ? null : dotRepository.findById(dotId).orElseThrow(() -> LoiNghiepVu.khongTimThay("đợt đóng góp"));
        List<GiaoDichHo> ds = giaoDichRepository.findAll().stream()
                .filter(g -> g.getHoDan().getId().equals(hoDanId))
                .filter(g -> d == null || g.getDotDongGop().getId().equals(d.getId()))
                .sorted(Comparator.comparing(GiaoDichDongGop::getThoiDiemNop).reversed())
                .map(g -> new GiaoDichHo(g.getId(), g.getThoiDiemNop(), g.getDotDongGop().getId(), g.getDotDongGop().getMaDot(),
                        g.getDotDongGop().getTen(), g.getSoTien(), g.getHinhThuc().getTen(), g.getNguoiNop(), g.getGhiChu(),
                        phieuThuRepository.findByGiaoDichDongGopId(g.getId()).map(p -> p.getSoPhieu()).orElse(null)))
                .toList();
        BigDecimal tong = ds.stream().map(GiaoDichHo::soTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new ChiTietHo(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(), d == null ? null : d.getId(),
                d == null ? "Tất cả đợt" : d.getTen(), tong, ds,
                ds.isEmpty() ? "Hộ chưa có giao dịch đóng góp" + (d == null ? "" : " trong đợt này") + ". Đây không phải nợ." : null);
    }

    private static boolean khopCan(CanHo c, String toa, Integer tang) {
        return (toa == null || toa.equalsIgnoreCase(c.getToaNha())) && (tang == null || tang.equals(c.getTang()));
    }

    private static BigDecimal tong(List<GiaoDichDongGop> ds) {
        return ds.stream().map(GiaoDichDongGop::getSoTien).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    static BigDecimal phanTram(BigDecimal tong, BigDecimal mucTieu) {
        if (mucTieu == null || mucTieu.signum() == 0) return null;
        return tong.multiply(TRAM).divide(mucTieu, 2, RoundingMode.HALF_UP);
    }

    private static String trangThai(DotDongGop d, LocalDate homNay) {
        if (d.getTrangThai() == TrangThaiDotDongGop.DA_KET_THUC) return "DA_KET_THUC";
        if (homNay.isBefore(d.getTuNgay())) return "CHUA_BAT_DAU";
        if (homNay.isAfter(d.getDenNgay())) return "QUA_HAN";
        return "DANG_MO";
    }
}
