package com.bluemoon.service;

import com.bluemoon.dto.DongGopRequest;
import com.bluemoon.dto.HoTheoDotDTO;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.DotDongGop;
import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.LoaiPhieuThu;
import com.bluemoon.model.PhieuThu;
import com.bluemoon.model.TrangThaiDotDongGop;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.DotDongGopRepository;
import com.bluemoon.repository.GiaoDichDongGopRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.PhieuThuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BM-US-016 Ghi nhận đóng góp tự nguyện (MH-06, QD-11):
 * - AC-016A: đợt Đang mở + hộ hiệu lực → ghi giao dịch, phiếu thu, tổng đợt tăng đúng số tiền.
 * - AC-016B: danh sách hộ theo đợt có trạng thái "Chưa ghi nhận đóng góp", không có số nợ.
 * - AC-016C: số tiền ≤ 0 hoặc lẻ đồng bị từ chối; cùng mã thao tác chỉ lưu một giao dịch (gửi lại trả phiếu cũ).
 * - AC-016D: đợt đã kết thúc / quá ngày kết thúc / chưa bắt đầu → từ chối; lịch sử giữ nguyên.
 * Một hộ được đóng nhiều lần trong một đợt, mỗi lần một giao dịch.
 */
@Service
@RequiredArgsConstructor
public class DongGopService {
    private final DotDongGopRepository dotRepository;
    private final GiaoDichDongGopRepository giaoDichRepository;
    private final HoDanRepository hoDanRepository;
    private final PhieuThuRepository phieuThuRepository;
    private final PhieuThuService phieuThuService;
    private final NhatKyService nhatKyService;

    // READ_COMMITTED: sau khi chờ khóa phải đọc được giao dịch vừa ghi của yêu cầu trùng mã thao tác
    // (mức REPEATABLE READ mặc định của MySQL đọc theo ảnh chụp cũ nên không thấy).
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public ThuPhiService.KetQua ghiNhan(DongGopRequest req, Long nguoiThuId) {
        Optional<ThuPhiService.KetQua> cu = ketQuaCu(req);
        if (cu.isPresent()) return cu.get();
        DotDongGop d = dotRepository.khoa(req.dotDongGopId()).orElseThrow(() -> LoiNghiepVu.khongTimThay("đợt đóng góp"));
        cu = ketQuaCu(req);
        if (cu.isPresent()) return cu.get();

        LocalDate homNay = LocalDate.now();
        if (d.getTrangThai() == TrangThaiDotDongGop.DA_KET_THUC || homNay.isAfter(d.getDenNgay())) {
            throw LoiNghiepVu.xungDot("DOT_DA_KET_THUC", "Đợt vận động này đã kết thúc, hệ thống ngừng tiếp nhận đóng góp bổ sung.");
        }
        if (homNay.isBefore(d.getTuNgay())) {
            throw LoiNghiepVu.xungDot("DOT_CHUA_BAT_DAU", "Đợt vận động bắt đầu từ " + DinhDang.ngay(d.getTuNgay()) + ", chưa nhận đóng góp.");
        }
        BigDecimal soTien = req.soTien();
        if (soTien.signum() <= 0 || soTien.stripTrailingZeros().scale() > 0) {
            throw LoiNghiepVu.duLieuSai("soTien", "Số tiền đóng góp tự nguyện phải lớn hơn 0 đồng.");
        }
        if (soTien.compareTo(new BigDecimal("99999999999999")) > 0) {
            throw LoiNghiepVu.duLieuSai("soTien", "Số tiền vượt giới hạn lưu trữ.");
        }
        HoDan h = hoDanRepository.findById(req.hoDanId())
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("hoDanId", "Vui lòng chọn hộ gia đình đóng góp."));
        if (h.getTrangThai() != TrangThaiHieuLuc.HIEU_LUC) {
            throw LoiNghiepVu.xungDotTruong("HO_DAN_DA_NGUNG", "hoDanId", "Hộ " + h.getMaHo() + " đã ngừng hiệu lực, không ghi nhận đóng góp mới.");
        }
        LocalDateTime luc = LocalDateTime.now();
        GiaoDichDongGop g = new GiaoDichDongGop();
        g.setDotDongGop(d);
        g.setHoDan(h);
        g.setSoTien(soTien.setScale(0));
        g.setThoiDiemNop(luc);
        g.setMaThaoTac(req.maThaoTac());
        g.setNguoiThuId(nguoiThuId);
        g.setHinhThuc(req.hinhThuc());
        g.setNguoiNop(NguoiDungService.rongThanhNull(req.nguoiNop()));
        g.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        g = giaoDichRepository.saveAndFlush(g);
        PhieuThu p = phieuThuService.lap(LoaiPhieuThu.TU_NGUYEN, h, g.getSoTien(), req.hinhThuc(), g.getNguoiNop(), g.getGhiChu(),
                nguoiThuId, luc, null, g);
        nhatKyService.ghi(nguoiThuId, "GHI_NHAN_DONG_GOP", "DOT_DONG_GOP", d.getId(),
                "Hộ " + h.getMaHo() + " đóng góp " + ThuPhiService.dinhDang(g.getSoTien()) + " đ cho " + d.getMaDot() + ", phiếu " + p.getSoPhieu());
        return new ThuPhiService.KetQua(phieuThuService.sangDTO(p), true);
    }

    private Optional<ThuPhiService.KetQua> ketQuaCu(DongGopRequest req) {
        return giaoDichRepository.findByMaThaoTac(req.maThaoTac()).map(g -> {
            if (!g.getDotDongGop().getId().equals(req.dotDongGopId()) || !g.getHoDan().getId().equals(req.hoDanId())) {
                throw LoiNghiepVu.xungDot("MA_THAO_TAC_DA_DUNG", "Mã thao tác đã dùng cho một giao dịch khác. Đóng hộp và mở lại.");
            }
            PhieuThu p = phieuThuRepository.findByGiaoDichDongGopId(g.getId()).orElseThrow();
            return new ThuPhiService.KetQua(phieuThuService.sangDTO(p).danhDauGhiTruoc(), false);
        });
    }

    /** AC-016B: hộ đang hiệu lực kèm số lần, tổng đã đóng cho đợt; chưa đóng = CHUA_GHI_NHAN, không có cột nợ. */
    @Transactional(readOnly = true)
    public TrangKetQua<HoTheoDotDTO> hoTheoDot(Long dotId, String tuKhoa, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        if (!dotRepository.existsById(dotId)) throw LoiNghiepVu.khongTimThay("đợt đóng góp");
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        Page<HoDan> trang = hoDanRepository.timKiem(TrangThaiHieuLuc.HIEU_LUC, tk, PageRequest.of(page, size, Sort.by("maHo")));
        Map<Long, Object[]> tong = new HashMap<>();
        List<Long> ids = trang.getContent().stream().map(HoDan::getId).toList();
        if (!ids.isEmpty()) giaoDichRepository.tongTheoHo(dotId, ids).forEach(r -> tong.put((Long) r[0], r));
        return TrangKetQua.tu(trang, h -> {
            Object[] r = tong.get(h.getId());
            long soLan = r == null ? 0 : ((Number) r[1]).longValue();
            BigDecimal tien = r == null ? BigDecimal.ZERO : (BigDecimal) r[2];
            return new HoTheoDotDTO(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(), soLan, tien,
                    soLan > 0 ? "DA_DONG_GOP" : "CHUA_GHI_NHAN");
        });
    }
}
