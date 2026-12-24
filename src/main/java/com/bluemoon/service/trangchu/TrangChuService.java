package com.bluemoon.service.trangchu;

import com.bluemoon.dto.TongQuanDTO;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.model.TrangThaiDotDongGop;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import com.bluemoon.repository.ThongKeBangKeRepository;
import com.bluemoon.service.thongke.ThongKeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Sprint 5 – số liệu tài chính Trang chủ (Phần 04). Dùng lại ThongKeService.thongKePhi (MH-09) để số liệu Trang chủ
 * luôn khớp màn hình thống kê: đã thu / còn thiếu của kỳ, số hộ quá hạn (mọi kỳ), đợt đóng góp đang mở.
 */
@Service
@RequiredArgsConstructor
public class TrangChuService {
    private static final BigDecimal TRAM = BigDecimal.valueOf(100);

    private final ThongKeService thongKeService;
    private final ThongKeBangKeRepository thongKeBangKeRepository;
    private final DotDongGopRepository dotRepository;
    private final GiaoDichDongGopRepository giaoDichDongGopRepository;

    @Transactional(readOnly = true)
    public TongQuanDTO.TaiChinh taiChinh() {
        LocalDate homNay = LocalDate.now();
        YearMonth thangNay = YearMonth.from(homNay);
        LocalDate kyGanNhat = thongKeBangKeRepository.kyPhatHanhGanNhat(thangNay.atDay(1));
        String ky = null;
        BigDecimal phaiThu = BigDecimal.ZERO, daThu = BigDecimal.ZERO, conThieu = BigDecimal.ZERO, tyLe = null;
        String ghiChu;
        if (kyGanNhat != null) {
            ThongKeService.ThongKePhi tk = thongKeService.thongKePhi(YearMonth.from(kyGanNhat).toString(), null);
            ky = tk.thang();
            phaiThu = tk.phaiThu();
            daThu = tk.daThu();
            conThieu = tk.conThieu();
            tyLe = tk.tyLeTheoTien();
            ghiChu = YearMonth.from(kyGanNhat).equals(thangNay) ? "Kỳ hiện tại " + thangNay.getMonthValue() + "/" + thangNay.getYear()
                    : "Tháng " + thangNay.getMonthValue() + "/" + thangNay.getYear() + " chưa phát hành thông báo phí; đang hiện kỳ đã phát hành gần nhất.";
        } else {
            ghiChu = "Chưa có kỳ thu nào được phát hành.";
        }
        List<BangKeThu> quaHan = thongKeBangKeRepository.quaHan(TrangThaiBangKe.DA_PHAT_HANH, homNay);
        Set<Long> hoQuaHan = quaHan.stream().map(b -> b.getHoDan().getId()).collect(Collectors.toSet());
        BigDecimal tienQuaHan = quaHan.stream().map(BangKeThu::getTongTien).reduce(BigDecimal.ZERO, BigDecimal::add);
        List<TongQuanDTO.DotDangMo> dot = dotRepository.findAll().stream()
                .filter(d -> d.getTrangThai() == TrangThaiDotDongGop.DANG_MO && !homNay.isBefore(d.getTuNgay()) && !homNay.isAfter(d.getDenNgay()))
                .sorted(Comparator.comparing(DotDongGop::getDenNgay))
                .map(d -> {
                    BigDecimal tong = giaoDichDongGopRepository.tongTien(d.getId());
                    BigDecimal pt = d.getMucTieu() == null || d.getMucTieu().signum() == 0 ? null
                            : tong.multiply(TRAM).divide(d.getMucTieu(), 2, RoundingMode.HALF_UP);
                    return new TongQuanDTO.DotDangMo(d.getId(), d.getMaDot(), d.getTen(), d.getDenNgay(), tong, d.getMucTieu(), pt,
                            giaoDichDongGopRepository.soHoThamGia(d.getId()));
                }).toList();
        return new TongQuanDTO.TaiChinh(ky, kyGanNhat != null && YearMonth.from(kyGanNhat).equals(thangNay), phaiThu, daThu, conThieu,
                tyLe, hoQuaHan.size(), tienQuaHan, dot, ghiChu);
    }
}
