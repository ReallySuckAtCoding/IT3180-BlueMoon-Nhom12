package com.bluemoon.service;

import com.bluemoon.dto.KetThucRequest;
import com.bluemoon.dto.TamTruTamVangDTO;
import com.bluemoon.dto.TamTruTamVangRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.*;
import com.bluemoon.repository.CuTruRepository;
import com.bluemoon.repository.NhanKhauRepository;
import com.bluemoon.repository.TamTruTamVangRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

/**
 * BM-US-009 Tạm trú/tạm vắng: khoảng [tuNgay, denNgay] tính cả ngày kết thúc (Sprint 5 – LG-21; trước là [tuNgay, denNgay))
 * (AC-009A); tạm vắng đúng 1 ngày ghi từ = đến; chặn ngày kết thúc trước ngày bắt đầu
 * và khoảng chồng nhau của cùng một người (AC-009B); không có xóa – chỉ kết thúc, lịch sử giữ nguyên (AC-009C).
 */
@Service
@RequiredArgsConstructor
public class TamTruTamVangService {

    public static final String MA_NGAY_SAI = "NGAY_KET_THUC_KHONG_HOP_LE";

    private final TamTruTamVangRepository repository;
    private final NhanKhauRepository nhanKhauRepository;
    private final CuTruRepository cuTruRepository;
    private final NhatKyService nhatKyService;

    @Transactional(readOnly = true)
    public TrangKetQua<TamTruTamVangDTO> danhSach(LoaiTamTruTamVang loai, Long nhanKhauId, String tuKhoa,
                                                  LocalDate hieuLucNgay, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        LocalDate homNay = LocalDate.now();
        return TrangKetQua.tu(repository.timKiem(loai, nhanKhauId, tk, hieuLucNgay,
                        PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "tuNgay").and(Sort.by(Sort.Direction.DESC, "id")))),
                t -> TamTruTamVangDTO.tu(t, homNay));
    }

    @Transactional
    public TamTruTamVangDTO tao(TamTruTamVangRequest req, Long nguoiThucHienId) {
        NhanKhau n = nhanKhauRepository.khoa(req.nhanKhauId())
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("nhanKhauId", "Nhân khẩu không tồn tại."));
        kiemTraKhoang(req.tuNgay(), req.denNgay());
        CuTru c = cuTruRepository.findByNhanKhauIdOrderByTuNgayAsc(n.getId()).stream()
                .filter(x -> x.hieuLucTai(req.tuNgay())).findFirst()
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("tuNgay",
                        "Tại ngày bắt đầu, nhân khẩu không thuộc hộ nào. Kiểm tra lịch sử cư trú."));
        chanChong(n.getId(), null, req.tuNgay(), req.denNgay());
        TamTruTamVang t = new TamTruTamVang();
        t.setNhanKhau(n);
        t.setHoDan(c.getHoDan());
        t.setLoai(req.loai());
        t.setTuNgay(req.tuNgay());
        t.setDenNgay(req.denNgay());
        t.setDiaChi(req.diaChi().trim());
        t.setLyDo(req.lyDo().trim());
        t.setNguoiGhiId(nguoiThucHienId);
        t = repository.save(t);
        nhatKyService.ghi(nguoiThucHienId, "GHI_" + req.loai().name(), "NHAN_KHAU", n.getId(),
                req.loai().getTen() + " " + n.getMaNhanKhau() + " từ " + DinhDang.ngay(req.tuNgay())
                        + (req.denNgay() == null ? " (chưa có ngày kết thúc)" : " đến hết " + DinhDang.ngay(req.denNgay()))
                        + ", địa chỉ " + t.getDiaChi());
        return TamTruTamVangDTO.tu(t, LocalDate.now());
    }

    /** Kết thúc/đổi ngày kết thúc; không xóa bản ghi để giữ lịch sử (AC-009C). */
    @Transactional
    public TamTruTamVangDTO ketThuc(Long id, KetThucRequest req, Long nguoiThucHienId) {
        TamTruTamVang t = repository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("bản ghi tạm trú/tạm vắng"));
        nhanKhauRepository.khoa(t.getNhanKhau().getId());
        kiemTraKhoang(t.getTuNgay(), req.denNgay());
        chanChong(t.getNhanKhau().getId(), t.getId(), t.getTuNgay(), req.denNgay());
        LocalDate cu = t.getDenNgay();
        t.setDenNgay(req.denNgay());
        nhatKyService.ghi(nguoiThucHienId, "KET_THUC_" + t.getLoai().name(), "NHAN_KHAU", t.getNhanKhau().getId(),
                "Kết thúc " + t.getLoai().getTen().toLowerCase() + " " + t.getNhanKhau().getMaNhanKhau() + " từ "
                        + DinhDang.ngay(t.getTuNgay()) + ": ngày kết thúc " + (cu == null ? "(trống)" : DinhDang.ngay(cu)) + " → " + DinhDang.ngay(req.denNgay()));
        return TamTruTamVangDTO.tu(t, LocalDate.now());
    }

    private static void kiemTraKhoang(LocalDate tu, LocalDate den) {
        if (den != null && den.isBefore(tu)) {
            String tb = "Ngày kết thúc không được trước ngày bắt đầu (" + DinhDang.ngay(tu) + "). Tạm vắng 1 ngày: chọn ngày kết thúc bằng ngày bắt đầu.";
            throw new LoiNghiepVu(HttpStatus.BAD_REQUEST, MA_NGAY_SAI, tb, Map.of("denNgay", tb));
        }
    }

    /** Hai khoảng đóng [a,b] và [c,d] chồng nhau khi a ≤ d và c ≤ b (null = không giới hạn) – LG-21. */
    private void chanChong(Long nhanKhauId, Long boQuaId, LocalDate tu, LocalDate den) {
        repository.findByNhanKhauIdOrderByTuNgayDesc(nhanKhauId).stream()
                .filter(x -> !x.getId().equals(boQuaId))
                .filter(x -> (den == null || !x.getTuNgay().isAfter(den)) && (x.getDenNgay() == null || !tu.isAfter(x.getDenNgay())))
                .findFirst()
                .ifPresent(x -> {
                    String tb = "Khoảng thời gian chồng với " + x.getLoai().getTen().toLowerCase() + " từ " + DinhDang.ngay(x.getTuNgay())
                            + (x.getDenNgay() == null ? " (chưa kết thúc)" : " đến hết " + DinhDang.ngay(x.getDenNgay())) + ".";
                    throw new LoiNghiepVu(HttpStatus.CONFLICT, BienDongService.MA_XUNG_DOT, tb, Map.of("tuNgay", tb));
                });
    }
}
