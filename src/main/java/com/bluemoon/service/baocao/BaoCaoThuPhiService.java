package com.bluemoon.service.baocao;

import com.bluemoon.service.NhatKyService;
import com.bluemoon.service.baocao.BangBaoCao.Cot;
import com.bluemoon.service.thongke.ThongKeService;
import com.bluemoon.service.tracuu.TraCuuKhoanThuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Sprint 4 – Part-04 (Hoàng Việt Anh). BM-US-020 Xuất báo cáo thu phí (AC-020A…C, QD-13).
 * File XLSX dựng từ CÙNG kết quả mà màn hình MH-08/09/10 hiển thị (ThongKeService, TraCuuKhoanThuService),
 * nên chi tiết và tổng trong file khớp màn hình (AC-020A). Bộ lọc rỗng → "Không có dữ liệu" (AC-020B).
 * Quyền KHOAN_THU_XEM kiểm tra ở controller; lỗi tham số trả JSON lỗi, không trả file (AC-020C). PDF chưa cam kết.
 */
@Service
@RequiredArgsConstructor
public class BaoCaoThuPhiService {
    private static final DateTimeFormatter TEN_FILE = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private static final Map<String, String> TEN_TRANG_THAI = Map.of("DA_NOP", "Đã nộp", "CHUA_NOP", "Chưa nộp", "QUA_HAN", "Quá hạn",
            "DA_DONG_GOP", "Đã đóng góp", "DANG_MO", "Đang mở", "DA_KET_THUC", "Đã kết thúc");

    private final ThongKeService thongKeService;
    private final TraCuuKhoanThuService traCuuService;
    private final NhatKyService nhatKyService;

    public record FileBaoCao(String tenFile, byte[] noiDung) {
    }

    private static String tt(String ma) {
        return ma == null ? "" : TEN_TRANG_THAI.getOrDefault(ma, ma);
    }

    // ---------- MH-09: phí bắt buộc ----------
    public BangBaoCao baoCaoPhi(ThongKeService.ThongKePhi k) {
        List<List<Object>> tongHop = List.of(
                List.of("Phải thu", k.phaiThu()), List.of("Đã thu", k.daThu()), List.of("Còn thiếu", k.conThieu()),
                List.of("Tỷ lệ đã thu theo tiền (%)", k.tyLeTheoTien() == null ? "Không áp dụng" : k.tyLeTheoTien()),
                List.of("Số hộ phát hành", k.soHoPhatHanh()), List.of("Số hộ đã nộp", k.soHoDaNop()),
                List.of("Số hộ chưa nộp", k.soHoChuaNop()), List.of("Số hộ quá hạn", k.soHoQuaHan()));
        List<List<Object>> loai = k.theoLoaiPhi().stream().map(l -> List.<Object>of(l.tenLoaiPhi(), l.phaiThu(), l.daThu(), l.conThieu())).toList();
        List<List<Object>> quaHan = k.hoQuaHan().stream().map(h -> List.<Object>of(h.maHo(), h.maCanHo(), h.tenChuHo(), h.hanNop(),
                h.soNgayQuaHan(), h.conThieu())).toList();
        List<List<Object>> chiTiet = k.chiTiet().stream().map(h -> List.<Object>of(h.maHo(), h.maCanHo(), h.tenChuHo(), h.maBangKe(),
                h.hanNop(), h.phaiThu(), h.daThu(), h.conThieu(), tt(h.trangThai()))).toList();
        return new BangBaoCao.Dung("Báo cáo thu phí bắt buộc kỳ " + k.thang().substring(5) + "/" + k.thang().substring(0, 4))
                .loc("Kỳ", k.thang()).loc("Ngày đối chiếu quá hạn", k.ngayDoiChieu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                .chot(k.thoiDiemChot())
                .phan("Tổng hợp", List.of(Cot.chu("Chỉ tiêu"), Cot.tien("Giá trị")), new ArrayList<>(tongHop), null)
                .phan("Theo loại phí", List.of(Cot.chu("Loại phí"), Cot.tien("Phải thu"), Cot.tien("Đã thu"), Cot.tien("Còn thiếu")), loai,
                        loai.isEmpty() ? null : List.of("Tổng", k.phaiThu(), k.daThu(), k.conThieu()))
                .phan("Hộ quá hạn", List.of(Cot.chu("Mã hộ"), Cot.chu("Căn hộ"), Cot.chu("Chủ hộ"), Cot.ngay("Hạn nộp"), Cot.so("Số ngày quá hạn"),
                        Cot.tien("Còn thiếu")), quaHan, null)
                .phan("Chi tiết theo hộ", List.of(Cot.chu("Mã hộ"), Cot.chu("Căn hộ"), Cot.chu("Chủ hộ"), Cot.chu("Mã bảng kê"), Cot.ngay("Hạn nộp"),
                        Cot.tien("Phải thu"), Cot.tien("Đã thu"), Cot.tien("Còn thiếu"), Cot.chu("Trạng thái")), chiTiet,
                        chiTiet.isEmpty() ? null : List.of("Tổng", "", "", "", "", k.phaiThu(), k.daThu(), k.conThieu(), ""))
                .xong();
    }

    // ---------- MH-10: đóng góp tự nguyện ----------
    public BangBaoCao baoCaoDongGop(ThongKeService.ThongKeDongGop k) {
        List<List<Object>> dot = k.theoDot().stream().map(d -> List.<Object>of(d.maDot(), d.ten(), d.tuNgay(), d.denNgay(), tt(d.trangThai()),
                d.soGiaoDich(), d.soHoThamGia(), d.tongTien())).toList();
        List<List<Object>> ho = k.hoThamGia().stream().map(h -> List.<Object>of(h.maHo(), h.maCanHo(), h.tenChuHo(), h.soLan(), h.tongTien())).toList();
        return new BangBaoCao.Dung("Báo cáo đóng góp tự nguyện" + (k.maDot() == null ? "" : " – " + k.maDot()))
                .loc("Đợt", k.maDot() == null ? "Tất cả đợt" : k.maDot() + " – " + k.tenDot())
                .loc("Mẫu số tỷ lệ tham gia", k.ghiChuMauSo())
                .chot(k.thoiDiemChot())
                .phan("Tổng hợp", List.of(Cot.chu("Chỉ tiêu"), Cot.tien("Giá trị")), new ArrayList<>(List.of(
                        List.of("Tổng thực nhận", k.tongTien()), List.of("Số giao dịch", k.soGiaoDich()),
                        List.of("Số hộ tham gia (đếm một lần)", k.soHoThamGia()),
                        List.of("Tỷ lệ hộ tham gia (%)", k.tyLeThamGia() == null ? "Không áp dụng" : k.tyLeThamGia()))), null)
                .phan("Theo đợt", List.of(Cot.chu("Mã đợt"), Cot.chu("Tên đợt"), Cot.ngay("Từ ngày"), Cot.ngay("Đến ngày"), Cot.chu("Trạng thái"),
                        Cot.so("Số giao dịch"), Cot.so("Số hộ"), Cot.tien("Tổng thực nhận")), dot, null)
                .phan("Hộ tham gia (không có cột nợ: đóng góp là tự nguyện)", List.of(Cot.chu("Mã hộ"), Cot.chu("Căn hộ"), Cot.chu("Chủ hộ"),
                        Cot.so("Số lần"), Cot.tien("Tổng đã đóng")), ho,
                        ho.isEmpty() ? null : List.of("Tổng", "", "", k.soGiaoDich(), k.tongTien()))
                .xong();
    }

    // ---------- MH-08: kết quả tra cứu ----------
    public BangBaoCao baoCaoTraCuu(TraCuuKhoanThuService.BoLoc loc, List<TraCuuKhoanThuService.DongTraCuu> ds) {
        BigDecimal phai = BigDecimal.ZERO, da = BigDecimal.ZERO, tn = BigDecimal.ZERO;
        List<List<Object>> dong = new ArrayList<>();
        for (TraCuuKhoanThuService.DongTraCuu d : ds) {
            if ("BAT_BUOC".equals(d.loai())) { phai = phai.add(d.phaiThu()); da = da.add(d.daThu()); } else tn = tn.add(d.daThu());
            List<Object> r = new ArrayList<>();
            r.add(d.tenLoai()); r.add(d.maHo()); r.add(d.maCanHo()); r.add(d.noiDung()); r.add(d.ky() != null ? d.ky() : d.maDot());
            r.add(d.phaiThu()); r.add(d.daThu()); r.add(d.conThieu()); r.add(tt(d.trangThai())); r.add(d.soPhieu() == null ? "" : d.soPhieu());
            dong.add(r);
        }
        BangBaoCao.Dung b = new BangBaoCao.Dung("Báo cáo tra cứu khoản thu");
        traCuuService.moTaBoLoc(loc).forEach(b::loc);
        List<Object> tong = new ArrayList<>(List.of("Tổng", "", "", "Tự nguyện: " + tn.toPlainString() + " đ", "", phai, da.add(tn), phai.subtract(da), "", ""));
        return b.chot(LocalDateTime.now())
                .phan("Khoản thu theo bộ lọc", List.of(Cot.chu("Loại"), Cot.chu("Mã hộ"), Cot.chu("Căn hộ"), Cot.chu("Nội dung"), Cot.chu("Kỳ / đợt"),
                        Cot.tien("Phải thu"), Cot.tien("Đã thu"), Cot.tien("Còn thiếu"), Cot.chu("Trạng thái"), Cot.chu("Số phiếu")), dong,
                        dong.isEmpty() ? null : tong)
                .xong();
    }

    @Transactional
    public FileBaoCao xuatPhi(String thang, String ngayChot, Long nguoiId, String tenNguoi) {
        return ghi(baoCaoPhi(thongKeService.thongKePhi(thang, ngayChot)), "bao-cao-phi-bat-buoc", nguoiId, tenNguoi);
    }

    @Transactional
    public FileBaoCao xuatDongGop(Long dotId, String ngayChot, Long nguoiId, String tenNguoi) {
        return ghi(baoCaoDongGop(thongKeService.thongKeDongGop(dotId, ngayChot)), "bao-cao-dong-gop", nguoiId, tenNguoi);
    }

    @Transactional
    public FileBaoCao xuatTraCuu(TraCuuKhoanThuService.BoLoc loc, Long nguoiId, String tenNguoi) {
        return ghi(baoCaoTraCuu(loc, traCuuService.timTatCa(loc)), "bao-cao-tra-cuu-khoan-thu", nguoiId, tenNguoi);
    }

    private FileBaoCao ghi(BangBaoCao bc, String tienTo, Long nguoiId, String tenNguoi) {
        LocalDateTime luc = LocalDateTime.now();
        byte[] noiDung = XuatXlsx.ghi(bc, luc, tenNguoi);
        nhatKyService.ghi(nguoiId, "XUAT_BAO_CAO", "BAO_CAO_THU_PHI", null, "Xuất " + bc.tieuDe() + ", lọc: " + bc.boLoc());
        return new FileBaoCao(tienTo + "-" + luc.format(TEN_FILE) + ".xlsx", noiDung);
    }
}
