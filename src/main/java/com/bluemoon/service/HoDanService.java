package com.bluemoon.service;

import com.bluemoon.dto.*;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.CanHo;
import com.bluemoon.model.DienTichCanHo;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.NhatKyHoatDongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

/** BM-US-006 phần hộ dân: AC-006A (tạo, tra cứu), AC-006B (trùng mã), AC-006D (không xóa vật lý). */
@Service
@RequiredArgsConstructor
public class HoDanService {

    private final HoDanRepository hoDanRepository;
    private final CanHoService canHoService;
    private final NhatKyService nhatKyService;
    private final NhatKyHoatDongRepository nhatKyRepository;

    @Transactional(readOnly = true)
    public TrangKetQua<HoDanDTO> timKiem(String tuKhoa, TrangThaiHieuLuc trangThai, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        return TrangKetQua.tu(hoDanRepository.timKiem(trangThai, tk, PageRequest.of(page, size, Sort.by("maHo"))),
                h -> sangDTO(h, false));
    }

    @Transactional(readOnly = true)
    public HoDanDTO chiTiet(Long id) {
        return sangDTO(tim(id), true);
    }

    @Transactional
    public HoDanDTO tao(HoDanRequest req, Long nguoiThucHienId) {
        String ma = req.maHo().trim().toUpperCase(Locale.ROOT);
        if (hoDanRepository.existsByMaHo(ma)) {
            throw LoiNghiepVu.xungDotTruong("MA_HO_DA_TON_TAI", "maHo", "Mã hộ " + ma + " đã tồn tại.");
        }
        CanHo c = canHoService.khoa(req.canHoId());
        if (c.getTrangThai() != TrangThaiHieuLuc.HIEU_LUC) {
            throw LoiNghiepVu.xungDotTruong("CAN_HO_DA_NGUNG", "canHoId", "Căn hộ đã ngừng hiệu lực.");
        }
        kiemTraChongLan(c, req.ngayBatDau());
        if (canHoService.dienTichTai(c.getId(), req.ngayBatDau()).isEmpty()) {
            throw LoiNghiepVu.duLieuSai("ngayBatDau",
                    "Căn hộ chưa có diện tích tính phí hiệu lực tại ngày bắt đầu. Kiểm tra lịch sử diện tích căn hộ.");
        }
        HoDan h = new HoDan();
        h.setMaHo(ma);
        h.setTenChuHo(req.tenChuHo().trim());
        h.setSoDienThoai(NguoiDungService.rongThanhNull(req.soDienThoai()));
        h.setCanHo(c);
        h.setNgayBatDau(req.ngayBatDau());
        h = hoDanRepository.save(h);
        nhatKyService.ghi(nguoiThucHienId, "TAO_HO_DAN", "HO_DAN", h.getId(),
                "Tạo hộ " + ma + " tại căn " + c.getMaCanHo() + ", chủ hộ " + h.getTenChuHo());
        return sangDTO(h, true);
    }

    @Transactional
    public HoDanDTO capNhat(Long id, CapNhatHoDanRequest req, Long nguoiThucHienId) {
        HoDan h = tim(id);
        if (h.getTrangThai() == TrangThaiHieuLuc.NGUNG) {
            throw LoiNghiepVu.xungDot("HO_DAN_DA_NGUNG", "Hộ đã ngừng hiệu lực, chỉ được xem.");
        }
        String truoc = h.getTenChuHo();
        h.setTenChuHo(req.tenChuHo().trim());
        h.setSoDienThoai(NguoiDungService.rongThanhNull(req.soDienThoai()));
        nhatKyService.ghi(nguoiThucHienId, "SUA_HO_DAN", "HO_DAN", h.getId(),
                "Sửa hộ " + h.getMaHo() + (truoc.equals(h.getTenChuHo()) ? "" : ": chủ hộ " + truoc + " → " + h.getTenChuHo()));
        return sangDTO(h, true);
    }

    /**
     * LG-10 (Sprint 5): một căn chỉ có một hộ cư trú tại mỗi ngày. Hộ mới ở khoảng [ngayBatDau, vô hạn) nên chồng với
     * mọi hộ cũ [bắt đầu, ngừng) có ngày ngừng trống hoặc sau ngày bắt đầu mới – kể cả hộ đã bấm "ngừng" với ngày tương lai.
     */
    private void kiemTraChongLan(CanHo c, LocalDate ngayBatDau) {
        for (HoDan k : hoDanRepository.findByCanHoIdOrderByNgayBatDauDesc(c.getId())) {
            if (k.getNgayNgung() == null) {
                throw LoiNghiepVu.xungDotTruong("CAN_HO_DA_CO_HO", "canHoId",
                        "Căn hộ " + c.getMaCanHo() + " đang có hộ hiện hành " + k.getMaHo() + ".");
            }
            if (ngayBatDau.isBefore(k.getNgayNgung())) {
                throw LoiNghiepVu.xungDotTruong("HO_CHONG_LAN_THOI_GIAN", "ngayBatDau",
                        "Căn hộ " + c.getMaCanHo() + " còn hộ " + k.getMaHo() + " cư trú từ " + DinhDang.ngay(k.getNgayBatDau())
                                + " đến hết " + DinhDang.ngay(k.getNgayNgung().minusDays(1))
                                + ". Ngày bắt đầu của hộ mới phải từ " + DinhDang.ngay(k.getNgayNgung()) + " trở đi.");
            }
        }
    }

    /** Ngừng hiệu lực thay cho xóa; giữ toàn bộ bản ghi và nhật ký (AC-006D). */
    @Transactional
    public HoDanDTO ngungHieuLuc(Long id, NgungHieuLucRequest req, Long nguoiThucHienId) {
        HoDan h = tim(id);
        if (h.getTrangThai() == TrangThaiHieuLuc.NGUNG) {
            throw LoiNghiepVu.xungDot("HO_DAN_DA_NGUNG", "Hộ đã ngừng hiệu lực từ " + DinhDang.ngay(h.getNgayNgung()) + ".");
        }
        if (req.ngayNgung().isBefore(h.getNgayBatDau())) {
            throw LoiNghiepVu.duLieuSai("ngayNgung", "Ngày ngừng không được trước ngày bắt đầu " + DinhDang.ngay(h.getNgayBatDau()) + ".");
        }
        h.setTrangThai(TrangThaiHieuLuc.NGUNG);
        h.setNgayNgung(req.ngayNgung());
        h.setLyDoNgung(req.lyDo().trim());
        nhatKyService.ghi(nguoiThucHienId, "NGUNG_HO_DAN", "HO_DAN", h.getId(),
                "Ngừng hiệu lực hộ " + h.getMaHo() + " từ " + DinhDang.ngay(req.ngayNgung()) + ". Lý do: " + h.getLyDoNgung());
        return sangDTO(h, true);
    }

    /** Yêu cầu xóa hộ luôn bị từ chối: hệ thống không xóa vật lý hồ sơ hộ (AC-006D). */
    public void xoa(Long id) {
        tim(id);
        throw LoiNghiepVu.xungDot("KHONG_XOA_VAT_LY",
                "Không xóa hồ sơ hộ để giữ lịch sử thu và cư trú. Dùng chức năng Ngừng hiệu lực.");
    }

    private HoDan tim(Long id) {
        return hoDanRepository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("hộ dân"));
    }

    private HoDanDTO sangDTO(HoDan h, boolean chiTiet) {
        CanHo c = h.getCanHo();
        Optional<DienTichCanHo> dt = canHoService.dienTichTai(c.getId(), LocalDate.now());
        return new HoDanDTO(h.getId(), h.getMaHo(), h.getTenChuHo(), h.getSoDienThoai(), c.getId(), c.getMaCanHo(),
                c.getToaNha(), dt.map(DienTichCanHo::getDienTich).orElse(null), dt.map(DienTichCanHo::getTuNgay).orElse(null),
                h.getNgayBatDau(), h.getTrangThai(), h.getNgayNgung(), h.getLyDoNgung(),
                chiTiet ? canHoService.lichSuDienTich(c.getId()) : null,
                chiTiet ? nhatKyRepository.findByDoiTuongAndDoiTuongIdOrderByThoiGianDescIdDesc("HO_DAN", h.getId()).stream()
                        .map(n -> new HoDanDTO.NhatKyDTO(n.getHanhDong(), n.getNoiDung(), n.getThoiGian())).toList()
                        : null);
    }
}
