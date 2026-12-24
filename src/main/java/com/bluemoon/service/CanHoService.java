package com.bluemoon.service;

import com.bluemoon.dto.*;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.CanHo;
import com.bluemoon.model.DienTichCanHo;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.CanHoRepository;
import com.bluemoon.repository.DienTichCanHoRepository;
import com.bluemoon.repository.HoDanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * BM-US-006 phần căn hộ: mã căn riêng với mã hộ (QD-05), diện tích tính phí > 0 có ngày hiệu lực
 * (AC-006C), không xóa vật lý mà ngừng hiệu lực.
 */
@Service
@RequiredArgsConstructor
public class CanHoService {

    private final CanHoRepository canHoRepository;
    private final DienTichCanHoRepository dienTichRepository;
    private final HoDanRepository hoDanRepository;
    private final NhatKyService nhatKyService;

    @Transactional(readOnly = true)
    public TrangKetQua<CanHoDTO> timKiem(String tuKhoa, TrangThaiHieuLuc trangThai, boolean conTrong, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        return TrangKetQua.tu(canHoRepository.timKiem(trangThai, tk, conTrong,
                PageRequest.of(page, size, Sort.by("maCanHo"))), c -> sangDTO(c, false));
    }

    @Transactional(readOnly = true)
    public CanHoDTO chiTiet(Long id) {
        return sangDTO(tim(id), true);
    }

    @Transactional
    public CanHoDTO tao(CanHoRequest req, Long nguoiThucHienId) {
        String ma = req.maCanHo().trim().toUpperCase(Locale.ROOT);
        if (canHoRepository.existsByMaCanHo(ma)) {
            throw LoiNghiepVu.xungDotTruong("MA_CAN_HO_DA_TON_TAI", "maCanHo", "Mã căn hộ " + ma + " đã tồn tại.");
        }
        CanHo c = new CanHo();
        c.setMaCanHo(ma);
        c.setToaNha(req.toaNha().trim());
        c.setTang(req.tang());
        c.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        c = canHoRepository.save(c);
        DienTichCanHo dt = new DienTichCanHo();
        dt.setCanHo(c);
        dt.setDienTich(req.dienTich());
        dt.setTuNgay(req.ngayHieuLuc());
        dt.setNguoiGhiId(nguoiThucHienId);
        dienTichRepository.save(dt);
        nhatKyService.ghi(nguoiThucHienId, "TAO_CAN_HO", "CAN_HO", c.getId(),
                "Tạo căn hộ " + ma + ", diện tích " + req.dienTich() + " m² từ " + DinhDang.ngay(req.ngayHieuLuc()));
        return sangDTO(c, true);
    }

    @Transactional
    public CanHoDTO capNhat(Long id, CapNhatCanHoRequest req, Long nguoiThucHienId) {
        CanHo c = tim(id);
        c.setToaNha(req.toaNha().trim());
        c.setTang(req.tang());
        c.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        nhatKyService.ghi(nguoiThucHienId, "SUA_CAN_HO", "CAN_HO", c.getId(), "Sửa thông tin căn hộ " + c.getMaCanHo());
        return sangDTO(c, true);
    }

    /**
     * Thêm phiên bản diện tích mới từ ngayHieuLuc: đóng phiên bản đang mở tại ngày đó ([từ, đến)),
     * giữ nguyên phiên bản cũ để kỳ đã phát hành không đổi số tiền (AC-006C).
     */
    @Transactional
    public CanHoDTO capNhatDienTich(Long id, DienTichRequest req, Long nguoiThucHienId) {
        CanHo c = tim(id);
        if (c.getTrangThai() == TrangThaiHieuLuc.NGUNG) {
            throw LoiNghiepVu.xungDot("CAN_HO_DA_NGUNG", "Căn hộ đã ngừng hiệu lực, không cập nhật diện tích.");
        }
        Optional<DienTichCanHo> dangMo = dienTichRepository.findFirstByCanHoIdAndDenNgayIsNull(id);
        if (dangMo.isPresent()) {
            DienTichCanHo cu = dangMo.get();
            if (!req.ngayHieuLuc().isAfter(cu.getTuNgay())) {
                throw LoiNghiepVu.xungDotTruong("NGAY_HIEU_LUC_KHONG_HOP_LE", "ngayHieuLuc",
                        "Ngày hiệu lực phải sau " + DinhDang.ngay(cu.getTuNgay()) + " (ngày bắt đầu của diện tích hiện hành).");
            }
            cu.setDenNgay(req.ngayHieuLuc());
        }
        DienTichCanHo moi = new DienTichCanHo();
        moi.setCanHo(c);
        moi.setDienTich(req.dienTich());
        moi.setTuNgay(req.ngayHieuLuc());
        moi.setNguoiGhiId(nguoiThucHienId);
        dienTichRepository.save(moi);
        nhatKyService.ghi(nguoiThucHienId, "DOI_DIEN_TICH", "CAN_HO", c.getId(),
                "Diện tích căn " + c.getMaCanHo() + " đổi thành " + req.dienTich() + " m² từ " + DinhDang.ngay(req.ngayHieuLuc()));
        return sangDTO(c, true);
    }

    @Transactional
    public CanHoDTO ngungHieuLuc(Long id, Long nguoiThucHienId) {
        CanHo c = tim(id);
        if (c.getTrangThai() == TrangThaiHieuLuc.NGUNG) {
            throw LoiNghiepVu.xungDot("CAN_HO_DA_NGUNG", "Căn hộ đã ngừng hiệu lực.");
        }
        if (hoDanRepository.findByCanHoIdOrderByNgayBatDauDesc(id).stream()
                .anyMatch(h -> h.getNgayNgung() == null || h.getNgayNgung().isAfter(LocalDate.now()))) {
            throw LoiNghiepVu.xungDot("CAN_HO_CON_HO_HIEN_HANH",
                    "Căn hộ đang có hộ hiện hành. Ngừng hiệu lực hộ trước khi ngừng căn hộ.");
        }
        c.setTrangThai(TrangThaiHieuLuc.NGUNG);
        nhatKyService.ghi(nguoiThucHienId, "NGUNG_CAN_HO", "CAN_HO", c.getId(), "Ngừng hiệu lực căn hộ " + c.getMaCanHo());
        return sangDTO(c, true);
    }

    // ---- hỗ trợ dùng chung với HoDanService ----
    /** Khóa dòng căn hộ trong giao dịch tạo hộ (LG-10). */
    CanHo khoa(Long id) {
        return canHoRepository.khoa(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("căn hộ"));
    }

    CanHo tim(Long id) {
        return canHoRepository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("căn hộ"));
    }

    List<CanHoDTO.LichSuDienTichDTO> lichSuDienTich(Long canHoId) {
        return dienTichRepository.findByCanHoIdOrderByTuNgayDesc(canHoId).stream()
                .map(d -> new CanHoDTO.LichSuDienTichDTO(d.getId(), d.getDienTich(), d.getTuNgay(), d.getDenNgay()))
                .toList();
    }

    /** Diện tích hiệu lực tại một ngày (null nếu chưa có phiên bản nào hiệu lực). */
    Optional<DienTichCanHo> dienTichTai(Long canHoId, LocalDate ngay) {
        return dienTichRepository.findByCanHoIdOrderByTuNgayDesc(canHoId).stream()
                .filter(d -> d.hieuLucTai(ngay)).findFirst();
    }

    private CanHoDTO sangDTO(CanHo c, boolean coLichSu) {
        Optional<DienTichCanHo> dt = dienTichTai(c.getId(), LocalDate.now());
        // LG-10: hộ hiện hành = hộ đang cư trú hôm nay (hộ ngừng với ngày tương lai vẫn hiện tới hết ngày trước ngày ngừng)
        Optional<HoDan> ho = hoDanRepository.cuTruTai(c.getId(), LocalDate.now()).stream().findFirst();
        return new CanHoDTO(c.getId(), c.getMaCanHo(), c.getToaNha(), c.getTang(), c.getTrangThai(), c.getGhiChu(),
                dt.map(DienTichCanHo::getDienTich).orElse(null), dt.map(DienTichCanHo::getTuNgay).orElse(null),
                ho.map(HoDan::getMaHo).orElse(null), ho.map(HoDan::getId).orElse(null),
                coLichSu ? lichSuDienTich(c.getId()) : null);
    }
}
