package com.bluemoon.service;

import com.bluemoon.dto.PhieuThuDTO;
import com.bluemoon.dto.ThuPhiRequest;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.DongPhaiThu;
import com.bluemoon.model.GiaoDichThuPhi;
import com.bluemoon.model.LoaiPhieuThu;
import com.bluemoon.model.PhanBoThuPhi;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.repository.BangKeThuRepository;
import com.bluemoon.repository.GiaoDichThuPhiRepository;
import com.bluemoon.repository.PhanBoThuPhiRepository;
import com.bluemoon.repository.PhieuThuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BM-US-015 Ghi nhận thu phí bắt buộc (MH-05). Thứ tự xử lý (biểu đồ tuần tự 5.3 dự thảo):
 * 1) cùng mã thao tác đã ghi → trả lại phiếu cũ (AC-015C); 2) khóa dòng bảng kê PESSIMISTIC_WRITE (AC-015D);
 * 3) kiểm tra lại mã thao tác sau khi có khóa; 4) bảng kê phải Đã phát hành, chưa nộp; 5) số tiền phải đúng bằng tổng (AC-015B, QD-10);
 * 6) lưu giao dịch → phân bổ từng dòng → phiếu thu → đổi trạng thái → nhật ký, tất cả trong một giao dịch CSDL (AC-015E).
 */
@Service
@RequiredArgsConstructor
public class ThuPhiService {
    private final BangKeThuRepository bangKeRepository;
    private final GiaoDichThuPhiRepository giaoDichRepository;
    private final PhanBoThuPhiRepository phanBoRepository;
    private final PhieuThuRepository phieuThuRepository;
    private final PhieuThuService phieuThuService;
    private final NhatKyService nhatKyService;

    /** Kết quả: phiếu thu và cờ mới tạo (201) hay trả lại kết quả cũ (200). */
    public record KetQua(PhieuThuDTO phieu, boolean moiTao) {
    }

    // READ_COMMITTED: sau khi chờ khóa phải đọc được giao dịch vừa ghi của yêu cầu trùng mã thao tác
    // (mức REPEATABLE READ mặc định của MySQL đọc theo ảnh chụp cũ nên không thấy).
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public KetQua thu(ThuPhiRequest req, Long nguoiThuId) {
        Optional<KetQua> cu = ketQuaCu(req);
        if (cu.isPresent()) return cu.get();

        BangKeThu b = bangKeRepository.khoa(req.bangKeId()).orElseThrow(() -> LoiNghiepVu.khongTimThay("bảng kê"));
        cu = ketQuaCu(req); // yêu cầu trùng mã đã chờ khóa: người trước vừa ghi xong
        if (cu.isPresent()) return cu.get();

        if (b.getTrangThai() == TrangThaiBangKe.DU_THAO) {
            throw LoiNghiepVu.xungDot("BANG_KE_CHUA_PHAT_HANH", "Bảng kê đang ở trạng thái Dự thảo, chưa phát hành nên chưa thu được.");
        }
        if (b.getTrangThai() == TrangThaiBangKe.DA_NOP) {
            String soPhieu = giaoDichRepository.findByBangKeId(b.getId())
                    .flatMap(g -> phieuThuRepository.findByGiaoDichThuPhiId(g.getId())).map(PhieuThu::getSoPhieu).orElse("?");
            throw new LoiNghiepVu(HttpStatus.CONFLICT, "BANG_KE_DA_NOP", "Bảng kê này đã được thu hoàn tất trước đó (Mã phiếu: "
                    + soPhieu + "). Không tạo giao dịch trùng lặp.", Map.of("soPhieu", soPhieu));
        }
        BigDecimal soTien = req.soTien();
        if (soTien.signum() <= 0 || soTien.stripTrailingZeros().scale() > 0 || soTien.compareTo(b.getTongTien()) != 0) {
            throw new LoiNghiepVu(HttpStatus.BAD_REQUEST, "SO_TIEN_KHONG_KHOP", "Số tiền thực nhận phải bằng đúng tổng số tiền phải thu của bảng kê ("
                    + dinhDang(b.getTongTien()) + " đ). Hệ thống chưa hỗ trợ thu một phần hoặc thu thừa.",
                    Map.of("soTien", "Phải bằng đúng " + dinhDang(b.getTongTien()) + " đ."));
        }

        LocalDateTime luc = LocalDateTime.now();
        GiaoDichThuPhi g = new GiaoDichThuPhi();
        g.setBangKe(b);
        g.setHoDan(b.getHoDan());
        g.setSoTien(b.getTongTien());
        g.setHinhThuc(req.hinhThuc());
        g.setNguoiNop(NguoiDungService.rongThanhNull(req.nguoiNop()));
        g.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        g.setMaThaoTac(req.maThaoTac());
        g.setNguoiThuId(nguoiThuId);
        g.setThoiDiemThu(luc);
        g = giaoDichRepository.saveAndFlush(g);
        g.setMaGiaoDich(PhieuThuService.maTheoId("GD", luc, g.getId()));

        List<PhanBoThuPhi> phanBo = new ArrayList<>();
        for (DongPhaiThu d : b.getDong()) {
            PhanBoThuPhi pb = new PhanBoThuPhi();
            pb.setGiaoDich(g);
            pb.setDongPhaiThu(d);
            pb.setSoTien(d.getSoTien()); // mỗi dòng nhận đủ số phải thu → còn thiếu 0 (AC-015A)
            phanBo.add(pb);
        }
        phanBoRepository.saveAll(phanBo);

        PhieuThu p = phieuThuService.lap(LoaiPhieuThu.BAT_BUOC, b.getHoDan(), b.getTongTien(), req.hinhThuc(), g.getNguoiNop(),
                g.getGhiChu(), nguoiThuId, luc, g, null);
        b.setTrangThai(TrangThaiBangKe.DA_NOP);
        nhatKyService.ghi(nguoiThuId, "THU_PHI_BAT_BUOC", "BANG_KE_THU", b.getId(),
                "Thu " + dinhDang(b.getTongTien()) + " đ (" + req.hinhThuc().getTen() + ") cho " + b.getMaBangKe()
                        + ", phiếu " + p.getSoPhieu() + ", giao dịch " + g.getMaGiaoDich());
        return new KetQua(phieuThuService.sangDTO(p), true);
    }

    private Optional<KetQua> ketQuaCu(ThuPhiRequest req) {
        return giaoDichRepository.findByMaThaoTac(req.maThaoTac()).map(g -> {
            if (!g.getBangKe().getId().equals(req.bangKeId())) {
                throw LoiNghiepVu.xungDot("MA_THAO_TAC_DA_DUNG", "Mã thao tác đã dùng cho một giao dịch khác. Đóng hộp thu và mở lại.");
            }
            PhieuThu p = phieuThuRepository.findByGiaoDichThuPhiId(g.getId()).orElseThrow();
            return new KetQua(phieuThuService.sangDTO(p).danhDauGhiTruoc(), false);
        });
    }

    static String dinhDang(BigDecimal v) {
        return String.format(java.util.Locale.forLanguageTag("vi-VN"), "%,d", v.longValue());
    }
}
