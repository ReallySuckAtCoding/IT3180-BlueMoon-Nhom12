package com.bluemoon.service;

import com.bluemoon.dto.PhieuThuDTO;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.GiaoDichThuPhi;
import com.bluemoon.model.HinhThucThanhToan;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.LoaiPhieuThu;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.repository.NguoiDungRepository;
import com.bluemoon.repository.PhanBoThuPhiRepository;
import com.bluemoon.repository.PhieuThuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Lập và đọc phiếu thu (MH-07). Không có sửa/xóa (QD-12). */
@Service
@RequiredArgsConstructor
public class PhieuThuService {
    private static final DateTimeFormatter MA_THANG = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter HIEN_THI_KY = DateTimeFormatter.ofPattern("MM/yyyy");

    private final PhieuThuRepository phieuThuRepository;
    private final PhanBoThuPhiRepository phanBoRepository;
    private final NguoiDungRepository nguoiDungRepository;

    /** Lưu phiếu rồi sinh số PT-yyyyMM-xxxxx từ id (không trùng khi lưu đồng thời). */
    PhieuThu lap(LoaiPhieuThu loai, HoDan hoDan, BigDecimal tongTien, HinhThucThanhToan hinhThuc, String nguoiNop, String ghiChu,
                 Long nguoiThuId, LocalDateTime luc, GiaoDichThuPhi gdBatBuoc, GiaoDichDongGop gdTuNguyen) {
        PhieuThu p = new PhieuThu();
        p.setLoai(loai);
        p.setHoDan(hoDan);
        p.setTongTien(tongTien);
        p.setHinhThuc(hinhThuc);
        p.setNguoiNop(nguoiNop);
        p.setGhiChu(ghiChu);
        p.setNguoiThuId(nguoiThuId);
        p.setThoiDiemLap(luc);
        p.setGiaoDichThuPhi(gdBatBuoc);
        p.setGiaoDichDongGop(gdTuNguyen);
        p = phieuThuRepository.saveAndFlush(p);
        p.setSoPhieu(maTheoId("PT", luc, p.getId()));
        return phieuThuRepository.saveAndFlush(p);
    }

    static String maTheoId(String tienTo, LocalDateTime luc, Long id) {
        return tienTo + "-" + luc.format(MA_THANG) + "-" + String.format("%05d", id);
    }

    @Transactional(readOnly = true)
    public PhieuThuDTO chiTiet(String soPhieu) {
        return sangDTO(phieuThuRepository.findBySoPhieu(soPhieu).orElseThrow(() -> LoiNghiepVu.khongTimThay("phiếu thu " + soPhieu)));
    }

    PhieuThuDTO sangDTO(PhieuThu p) {
        HoDan h = p.getHoDan();
        String maGd, maThaoTac, nguon, tenNguon;
        List<PhieuThuDTO.Dong> chiTiet;
        if (p.getLoai() == LoaiPhieuThu.BAT_BUOC) {
            GiaoDichThuPhi g = p.getGiaoDichThuPhi();
            BangKeThu b = g.getBangKe();
            maGd = g.getMaGiaoDich();
            maThaoTac = g.getMaThaoTac();
            nguon = b.getMaBangKe();
            tenNguon = "Bảng kê phí tháng " + b.getKy().format(HIEN_THI_KY);
            chiTiet = phanBoRepository.findByGiaoDichIdOrderById(g.getId()).stream()
                    .map(pb -> new PhieuThuDTO.Dong(pb.getDongPhaiThu().getLoaiPhi().getTen() + " tháng " + b.getKy().format(HIEN_THI_KY),
                            pb.getSoTien())).toList();
        } else {
            GiaoDichDongGop g = p.getGiaoDichDongGop();
            maGd = maTheoId("GDG", g.getThoiDiemNop(), g.getId());
            maThaoTac = g.getMaThaoTac();
            nguon = g.getDotDongGop().getMaDot();
            tenNguon = g.getDotDongGop().getTen();
            chiTiet = List.of(new PhieuThuDTO.Dong("Đóng góp tự nguyện: " + g.getDotDongGop().getTen(), g.getSoTien()));
        }
        String tenNguoiThu = p.getNguoiThuId() == null ? null
                : nguoiDungRepository.findById(p.getNguoiThuId()).map(n -> n.getHoTen()).orElse(null);
        return new PhieuThuDTO(p.getId(), p.getSoPhieu(), p.getLoai().name(), p.getLoai().getTen(), maGd, maThaoTac, p.getThoiDiemLap(),
                h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(), p.getNguoiNop(), p.getHinhThuc().name(),
                p.getHinhThuc().getTen(), p.getGhiChu(), p.getNguoiThuId(), tenNguoiThu, p.getTongTien(), DocSoTien.doc(p.getTongTien()),
                nguon, tenNguon, chiTiet, false);
    }
}
