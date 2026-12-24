package com.bluemoon.service;

import com.bluemoon.dto.BieuPhiDTO;
import com.bluemoon.dto.BieuPhiRequest;
import com.bluemoon.dto.LoaiPhiDTO;
import com.bluemoon.dto.XemTruocPhiDTO;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BieuPhi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.LoaiPhi;
import com.bluemoon.repository.BieuPhiRepository;
import com.bluemoon.repository.LoaiPhiRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BM-US-011 Biểu phí bắt buộc theo ngày hiệu lực:
 * - AC-011A: lưu phiên bản [tuNgay, denNgay) cho loại phí hợp lệ.
 * - AC-011B: thiếu/≤ 0 đơn giá, ngày sai, giai đoạn chồng nhau → báo lỗi.
 * - AC-011C: không sửa phiên bản đã lưu; đổi giá cho kỳ sau = phiên bản mới, phiên bản cũ chỉ được đóng
 *   ngày kết thúc (giá và ngày bắt đầu giữ nguyên) nên kỳ cũ tra lại vẫn ra giá cũ.
 * Quy ước (đề xuất, chờ nhóm chốt): biểu phí theo tháng tròn (QD-08) – ngày bắt đầu/kết thúc là ngày 1 của tháng,
 * không tạo phiên bản bắt đầu trước tháng hiện tại.
 */
@Service
@RequiredArgsConstructor
public class BieuPhiService {

    public static final String MA_CHONG = "BIEU_PHI_CHONG_GIAI_DOAN";

    private final LoaiPhiRepository loaiPhiRepository;
    private final BieuPhiRepository bieuPhiRepository;
    private final NhatKyService nhatKyService;

    @Transactional(readOnly = true)
    public List<LoaiPhiDTO> danhSachLoaiPhi(LocalDate ngay) {
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        return loaiPhiRepository.findAll(Sort.by("id")).stream()
                .map(l -> LoaiPhiDTO.tu(l, apDung(l.getId(), d).map(b -> BieuPhiDTO.tu(b, d)).orElse(null)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BieuPhiDTO> danhSach(Long loaiPhiId, LocalDate ngay) {
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        List<BieuPhi> ds = loaiPhiId == null ? bieuPhiRepository.findAll(Sort.by("loaiPhi.id").and(Sort.by(Sort.Direction.DESC, "tuNgay")))
                : bieuPhiRepository.findByLoaiPhiIdOrderByTuNgayDesc(loaiPhiId);
        return ds.stream().map(b -> BieuPhiDTO.tu(b, d)).toList();
    }

    @Transactional(readOnly = true)
    public BieuPhiDTO chiTiet(Long id) {
        return BieuPhiDTO.tu(bieuPhiRepository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("biểu phí")),
                LocalDate.now());
    }

    @Transactional(readOnly = true)
    public Optional<BieuPhi> apDung(Long loaiPhiId, LocalDate ngay) {
        return bieuPhiRepository.findByLoaiPhiIdOrderByTuNgayDesc(loaiPhiId).stream()
                .filter(b -> b.hieuLucTai(ngay)).findFirst();
    }

    @Transactional
    public BieuPhiDTO tao(BieuPhiRequest req, Long nguoiThucHienId) {
        LoaiPhi loai = loaiPhiRepository.findById(req.loaiPhiId())
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("loaiPhiId", "Vui lòng chọn loại phí cần cấu hình."));
        LocalDate tu = req.tuNgay(), den = req.denNgay();
        if (tu.getDayOfMonth() != 1) {
            throw LoiNghiepVu.duLieuSai("tuNgay", "Ngày bắt đầu hiệu lực phải là ngày 1 của tháng (tính phí theo tháng tròn).");
        }
        LocalDate dauThangNay = LocalDate.now().withDayOfMonth(1);
        if (tu.isBefore(dauThangNay)) {
            throw LoiNghiepVu.duLieuSai("tuNgay", "Không tạo biểu phí cho tháng đã qua; giá của kỳ cũ được giữ nguyên.");
        }
        if (den != null && !den.isAfter(tu)) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Ngày kết thúc phải sau ngày bắt đầu hiệu lực.");
        }
        if (den != null && den.getDayOfMonth() != 1) {
            throw LoiNghiepVu.duLieuSai("denNgay", "Ngày kết thúc (không gồm) phải là ngày 1 của tháng kế tiếp tháng áp dụng cuối.");
        }
        List<BieuPhi> ds = bieuPhiRepository.khoaTheoLoai(loai.getId());
        BieuPhi dongLai = null;
        for (BieuPhi v : ds) {
            boolean chong = (den == null || v.getTuNgay().isBefore(den)) && (v.getDenNgay() == null || tu.isBefore(v.getDenNgay()));
            if (!chong) continue;
            // Phiên bản đang mở (chưa có ngày kết thúc) bắt đầu trước tu: tự đóng tại tu để áp giá mới cho kỳ sau
            if (v.getDenNgay() == null && v.getTuNgay().isBefore(tu) && dongLai == null) {
                dongLai = v;
                continue;
            }
            String tb = "Khoảng thời gian hiệu lực bị xung đột với biểu phí hiện có (" + DinhDang.ngay(v.getTuNgay()) + " – "
                    + (v.getDenNgay() == null ? "không thời hạn" : "trước " + DinhDang.ngay(v.getDenNgay())) + ", đơn giá "
                    + v.getDonGia().stripTrailingZeros().toPlainString() + ").";
            throw new LoiNghiepVu(HttpStatus.CONFLICT, MA_CHONG, tb, Map.of("tuNgay", tb));
        }
        if (dongLai != null) {
            dongLai.setDenNgay(tu);
        }
        BieuPhi b = new BieuPhi();
        b.setLoaiPhi(loai);
        b.setDonGia(req.donGia().setScale(2, RoundingMode.UNNECESSARY));
        b.setTuNgay(tu);
        b.setDenNgay(den);
        b.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        b.setNguoiTaoId(nguoiThucHienId);
        b = bieuPhiRepository.save(b);
        nhatKyService.ghi(nguoiThucHienId, "THEM_BIEU_PHI", "BIEU_PHI", b.getId(),
                "Thêm biểu phí " + loai.getTen() + " " + b.getDonGia().stripTrailingZeros().toPlainString()
                        + " đ (" + loai.getCachTinh().getTen() + ") từ " + DinhDang.ngay(tu) + (den == null ? "" : " đến trước " + DinhDang.ngay(den))
                        + (dongLai == null ? "" : "; phiên bản trước (từ " + DinhDang.ngay(dongLai.getTuNgay()) + ", đơn giá "
                        + dongLai.getDonGia().stripTrailingZeros().toPlainString() + ") kết thúc tại " + DinhDang.ngay(tu)));
        return BieuPhiDTO.tu(b, LocalDate.now());
    }

    /** Xem trước số tiền một tháng cho một diện tích (MH-01). Làm tròn HALF_UP về đồng (QD-09). */
    @Transactional(readOnly = true)
    public XemTruocPhiDTO xemTruoc(Long loaiPhiId, BigDecimal dienTich, LocalDate ngay) {
        LoaiPhi loai = loaiPhiRepository.findById(loaiPhiId).orElseThrow(() -> LoiNghiepVu.khongTimThay("loại phí"));
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        BieuPhi b = apDung(loaiPhiId, d).orElseThrow(() -> new LoiNghiepVu(HttpStatus.NOT_FOUND, "CHUA_CO_BIEU_PHI",
                "Chưa có biểu phí " + loai.getTen() + " hiệu lực tại " + DinhDang.ngay(d) + "."));
        BigDecimal soTien;
        String congThuc;
        if (loai.getCachTinh() == CachTinhPhi.THEO_M2) {
            if (dienTich == null || dienTich.signum() <= 0) {
                throw LoiNghiepVu.duLieuSai("dienTich", "Nhập diện tích lớn hơn 0.");
            }
            soTien = dienTich.multiply(b.getDonGia()).setScale(0, RoundingMode.HALF_UP);
            congThuc = dienTich.stripTrailingZeros().toPlainString() + " m² × " + b.getDonGia().stripTrailingZeros().toPlainString() + " đ/m²";
        } else {
            soTien = b.getDonGia().setScale(0, RoundingMode.HALF_UP);
            congThuc = b.getDonGia().stripTrailingZeros().toPlainString() + " đ/hộ";
        }
        return new XemTruocPhiDTO(loai.getId(), loai.getTen(), d, b.getId(), b.getDonGia(), dienTich, soTien, congThuc);
    }
}
