package com.bluemoon.service;

import com.bluemoon.dto.BienDongDTO;
import com.bluemoon.dto.BienDongRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.*;
import com.bluemoon.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BM-US-008 Ghi nhận biến động nhân khẩu theo ngày hiệu lực D (QD-07):
 * - CHUYEN_DI: đóng bản ghi cư trú đang mở tại D (trước D vẫn thuộc hộ cũ, từ D không còn) – AC-008A.
 * - CHUYEN_DEN: mở bản ghi mới ở hộ đích từ D, chỉ khi người đó không còn cư trú ở đâu từ D.
 * - DOI_QUAN_HE: đóng tại D và mở lại cùng hộ với quan hệ mới.
 * Mọi mâu thuẫn với lịch sử trả 409, không ghi đè (AC-008B). Toàn bộ một biến động nằm trong một giao dịch:
 * lỗi ở bất kỳ bước nào thì không để lại bản ghi nửa vời.
 */
@Service
@RequiredArgsConstructor
public class BienDongService {

    public static final String MA_XUNG_DOT = "KHOANG_CU_TRU_XUNG_DOT";

    private final NhanKhauRepository nhanKhauRepository;
    private final CuTruRepository cuTruRepository;
    private final HoDanRepository hoDanRepository;
    private final BienDongNhanKhauRepository bienDongRepository;
    private final TamTruTamVangRepository tamTruRepository;
    private final NhatKyService nhatKyService;

    @Transactional(readOnly = true)
    public TrangKetQua<BienDongDTO> danhSach(Long nhanKhauId, Long hoDanId, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        return TrangKetQua.tu(bienDongRepository.timKiem(nhanKhauId, hoDanId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ngayHieuLuc").and(Sort.by(Sort.Direction.DESC, "id")))),
                BienDongDTO::tu);
    }

    @Transactional
    public BienDongDTO ghi(BienDongRequest req, Long nguoiThucHienId) {
        NhanKhau n = nhanKhauRepository.khoa(req.nhanKhauId())
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("nhanKhauId", "Nhân khẩu không tồn tại."));
        LocalDate d = req.ngayHieuLuc();
        if (d.isBefore(n.getNgaySinh())) {
            throw LoiNghiepVu.duLieuSai("ngayHieuLuc", "Ngày hiệu lực không được trước ngày sinh của nhân khẩu.");
        }
        List<CuTru> lichSu = cuTruRepository.findByNhanKhauIdOrderByTuNgayAsc(n.getId());
        Optional<CuTru> dangMo = lichSu.stream().filter(c -> c.getDenNgay() == null).findFirst();

        BienDongNhanKhau b = new BienDongNhanKhau();
        b.setNhanKhau(n);
        b.setLoai(req.loai());
        b.setNgayHieuLuc(d);
        b.setLyDo(req.lyDo().trim());
        b.setNguoiGhiId(nguoiThucHienId);

        switch (req.loai()) {
            case CHUYEN_DI -> {
                CuTru c = canBanGhiMo(dangMo, d, "chuyển đi");
                chanTamTruTamVangQuaNgay(n, d);
                c.setDenNgay(d);
                b.setHoCu(c.getHoDan());
                b.setQuanHeCu(c.getQuanHe());
            }
            case CHUYEN_DEN -> {
                if (req.hoDanMoiId() == null) throw LoiNghiepVu.duLieuSai("hoDanMoiId", "Chọn hộ chuyển đến.");
                if (req.quanHeMoi() == null) throw LoiNghiepVu.duLieuSai("quanHeMoi", "Chọn quan hệ với chủ hộ.");
                if (dangMo.isPresent()) {
                    throw xungDot("Nhân khẩu đang cư trú ở hộ " + dangMo.get().getHoDan().getMaHo() + " từ "
                            + DinhDang.ngay(dangMo.get().getTuNgay()) + ". Ghi chuyển đi khỏi hộ đó trước khi chuyển đến hộ mới.");
                }
                LocalDate ketThucCuoi = lichSu.stream().map(CuTru::getDenNgay).max(Comparator.naturalOrder()).orElse(null);
                if (ketThucCuoi != null && d.isBefore(ketThucCuoi)) {
                    throw xungDot("Ngày chuyển đến " + DinhDang.ngay(d) + " chồng lên lịch sử cư trú đã có (đến " + DinhDang.ngay(ketThucCuoi)
                            + "). Chọn ngày từ " + DinhDang.ngay(ketThucCuoi) + " trở đi.");
                }
                HoDan h = hoDanRepository.findById(req.hoDanMoiId())
                        .orElseThrow(() -> LoiNghiepVu.duLieuSai("hoDanMoiId", "Hộ không tồn tại."));
                if (h.getTrangThai() != TrangThaiHieuLuc.HIEU_LUC) {
                    throw LoiNghiepVu.xungDotTruong("HO_DAN_DA_NGUNG", "hoDanMoiId", "Hộ " + h.getMaHo() + " đã ngừng hiệu lực.");
                }
                if (d.isBefore(h.getNgayBatDau())) {
                    throw xungDot("Hộ " + h.getMaHo() + " bắt đầu từ " + DinhDang.ngay(h.getNgayBatDau()) + ", không nhận chuyển đến trước ngày này.");
                }
                if (req.quanHeMoi() == QuanHeChuHo.CHU_HO) chanHaiChuHo(cuTruRepository, h, n.getId(), d);
                moBanGhi(n, h, req.quanHeMoi(), d);
                b.setHoMoi(h);
                b.setQuanHeMoi(req.quanHeMoi());
            }
            case DOI_QUAN_HE -> {
                if (req.quanHeMoi() == null) throw LoiNghiepVu.duLieuSai("quanHeMoi", "Chọn quan hệ mới với chủ hộ.");
                CuTru c = canBanGhiMo(dangMo, d, "đổi quan hệ");
                if (c.getQuanHe() == req.quanHeMoi()) {
                    throw LoiNghiepVu.duLieuSai("quanHeMoi", "Quan hệ mới trùng quan hệ hiện tại.");
                }
                if (req.quanHeMoi() == QuanHeChuHo.CHU_HO) chanHaiChuHo(cuTruRepository, c.getHoDan(), n.getId(), d);
                c.setDenNgay(d);
                cuTruRepository.saveAndFlush(c);
                moBanGhi(n, c.getHoDan(), req.quanHeMoi(), d);
                b.setHoCu(c.getHoDan());
                b.setHoMoi(c.getHoDan());
                b.setQuanHeCu(c.getQuanHe());
                b.setQuanHeMoi(req.quanHeMoi());
            }
            default -> throw LoiNghiepVu.duLieuSai("loai", "Chỉ ghi được Chuyển đến, Chuyển đi hoặc Đổi quan hệ.");
        }
        b = bienDongRepository.save(b);
        nhatKyService.ghi(nguoiThucHienId, "GHI_BIEN_DONG", "NHAN_KHAU", n.getId(),
                req.loai().getTen() + " " + n.getMaNhanKhau() + " từ " + DinhDang.ngay(d)
                        + (b.getHoCu() != null ? ", hộ cũ " + b.getHoCu().getMaHo() : "")
                        + (b.getHoMoi() != null ? ", hộ mới " + b.getHoMoi().getMaHo() : "")
                        + (b.getQuanHeMoi() != null ? ", quan hệ " + b.getQuanHeMoi().getTen() : "")
                        + ". Lý do: " + b.getLyDo());
        return BienDongDTO.tu(b);
    }

    private CuTru canBanGhiMo(Optional<CuTru> dangMo, LocalDate d, String thaoTac) {
        CuTru c = dangMo.orElseThrow(() -> xungDot("Nhân khẩu hiện không cư trú ở hộ nào nên không thể " + thaoTac + "."));
        if (!d.isAfter(c.getTuNgay())) {
            throw xungDot("Ngày " + thaoTac + " phải sau ngày bắt đầu cư trú hiện tại (" + DinhDang.ngay(c.getTuNgay()) + ") ở hộ "
                    + c.getHoDan().getMaHo() + ".");
        }
        return c;
    }

    private void moBanGhi(NhanKhau n, HoDan h, QuanHeChuHo quanHe, LocalDate d) {
        CuTru moi = new CuTru();
        moi.setNhanKhau(n);
        moi.setHoDan(h);
        moi.setQuanHe(quanHe);
        moi.setTuNgay(d);
        cuTruRepository.save(moi);
    }

    /** Chuyển đi khi còn tạm trú/tạm vắng kéo qua ngày D là mâu thuẫn: yêu cầu kết thúc bản ghi đó trước. */
    private void chanTamTruTamVangQuaNgay(NhanKhau n, LocalDate d) {
        tamTruRepository.findByNhanKhauIdOrderByTuNgayDesc(n.getId()).stream()
                .filter(t -> t.getDenNgay() == null || !t.getDenNgay().isBefore(d)) // LG-21: ngày kết thúc tính cả ngày
                .findFirst()
                .ifPresent(t -> {
                    throw xungDot("Nhân khẩu có " + t.getLoai().getTen().toLowerCase() + " từ " + DinhDang.ngay(t.getTuNgay())
                            + (t.getDenNgay() == null ? " chưa kết thúc" : " đến hết " + DinhDang.ngay(t.getDenNgay()))
                            + ". Kết thúc bản ghi đó trước khi ghi chuyển đi.");
                });
    }

    /** Mỗi hộ tại một thời điểm có tối đa một chủ hộ (quan hệ mâu thuẫn – AC-008B). */
    static void chanHaiChuHo(CuTruRepository repo, HoDan h, Long nhanKhauId, LocalDate tu) {
        List<CuTru> ds = repo.cungQuanHeTuNgay(h.getId(), QuanHeChuHo.CHU_HO, nhanKhauId, tu);
        if (!ds.isEmpty()) {
            CuTru c = ds.get(0);
            String tb = "Hộ " + h.getMaHo() + " đã có chủ hộ " + c.getNhanKhau().getHoTen() + " từ " + DinhDang.ngay(c.getTuNgay())
                    + ". Ghi đổi quan hệ của chủ hộ hiện tại trước.";
            throw new LoiNghiepVu(HttpStatus.CONFLICT, "QUAN_HE_XUNG_DOT", tb, Map.of("quanHeMoi", tb, "quanHe", tb));
        }
    }

    private static LoiNghiepVu xungDot(String thongBao) {
        return new LoiNghiepVu(HttpStatus.CONFLICT, MA_XUNG_DOT, thongBao, Map.of("ngayHieuLuc", thongBao));
    }
}
