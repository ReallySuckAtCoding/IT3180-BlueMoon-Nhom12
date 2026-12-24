package com.bluemoon.service;

import com.bluemoon.dto.BangKeDTO;
import com.bluemoon.dto.KyThuDTO;
import com.bluemoon.dto.PhatHanhDTO;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.BieuPhi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.DienTichCanHo;
import com.bluemoon.model.DongPhaiThu;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.LoaiPhi;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.repository.BangKeThuRepository;
import com.bluemoon.repository.DienTichCanHoRepository;
import com.bluemoon.repository.GiaoDichThuPhiRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.LoaiPhiRepository;
import com.bluemoon.repository.PhieuThuRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * BM-US-013 Lập khoản phải thu tháng và BM-US-014 Phát hành thông báo (MH-03, MH-04).
 * Quy tắc (QD-08, QD-09, dự thảo D14–D16, chờ nhóm chốt):
 * - Lập cho hộ Đang hiệu lực tại ngày 1 của kỳ; diện tích và đơn giá lấy tại ngày 1 (thay đổi giữa kỳ áp dụng kỳ sau).
 * - Mỗi dòng = diện tích × đơn giá (THEO_M2) hoặc đơn giá (THEO_HO), làm tròn HALF_UP về đồng, rồi mới cộng tổng (AC-013D).
 * - Hộ thiếu diện tích/đơn giá vào danh sách lỗi, không lưu số 0 (AC-013B); hộ hợp lệ vẫn phát hành riêng được.
 * - Chạy lại chỉ tính lại bảng kê Dự thảo; bảng kê đã phát hành/đã nộp giữ nguyên (AC-013C).
 * - Phát hành bắt buộc hạn nộp ≥ hôm nay; sinh mã BK-yyyyMM-mã hộ; xem/in lại giữ cùng mã (AC-014A…C).
 */
@Service
@RequiredArgsConstructor
public class KyThuService {
    public static final DateTimeFormatter DINH_DANG_THANG = DateTimeFormatter.ofPattern("yyyy-MM");
    private static final DateTimeFormatter MA_THANG = DateTimeFormatter.ofPattern("yyyyMM");
    private static final DateTimeFormatter HIEN_THI = DateTimeFormatter.ofPattern("MM/yyyy");

    private final BangKeThuRepository bangKeRepository;
    private final HoDanRepository hoDanRepository;
    private final DienTichCanHoRepository dienTichRepository;
    private final LoaiPhiRepository loaiPhiRepository;
    private final BieuPhiService bieuPhiService;
    private final GiaoDichThuPhiRepository giaoDichRepository;
    private final PhieuThuRepository phieuThuRepository;
    private final NhatKyService nhatKyService;

    // ------------------------------------------------------------------ đọc

    @Transactional(readOnly = true)
    public List<Map<String, Object>> danhSachKy() {
        List<Map<String, Object>> kq = new ArrayList<>();
        for (LocalDate ky : bangKeRepository.cacKy()) {
            Map<String, Object> m = new HashMap<>();
            m.put("thang", ky.format(DINH_DANG_THANG));
            m.put("soDuThao", bangKeRepository.countByKyAndTrangThai(ky, TrangThaiBangKe.DU_THAO));
            m.put("soDaPhatHanh", bangKeRepository.countByKyAndTrangThai(ky, TrangThaiBangKe.DA_PHAT_HANH));
            m.put("soDaNop", bangKeRepository.countByKyAndTrangThai(ky, TrangThaiBangKe.DA_NOP));
            kq.add(m);
        }
        return kq;
    }

    @Transactional(readOnly = true)
    public KyThuDTO chiTiet(String thang) {
        YearMonth ym = docThang(thang);
        return dungKyThu(ym, null);
    }

    @Transactional(readOnly = true)
    public BangKeDTO bangKe(Long id) {
        return sangDTO(bangKeRepository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("bảng kê")), true);
    }

    /** MH-05: bảng kê đã phát hành (chưa nộp/quá hạn) và đã nộp, lọc theo kỳ, trạng thái, mã hộ/căn/chủ hộ. */
    @Transactional(readOnly = true)
    public TrangKetQua<BangKeDTO> timBangKe(String thang, String trangThai, String tuKhoa, int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        LocalDate ky = thang == null || thang.isBlank() ? null : docThang(thang).atDay(1);
        EnumSet<TrangThaiBangKe> ds;
        if (trangThai == null || trangThai.isBlank()) ds = EnumSet.of(TrangThaiBangKe.DA_PHAT_HANH, TrangThaiBangKe.DA_NOP);
        else {
            try {
                TrangThaiBangKe tt = TrangThaiBangKe.valueOf(trangThai);
                ds = EnumSet.of(tt);
            } catch (IllegalArgumentException e) {
                throw LoiNghiepVu.duLieuSai("trangThai", "Trạng thái bảng kê không hợp lệ.");
            }
        }
        String tk = tuKhoa == null || tuKhoa.isBlank() ? null : tuKhoa.trim();
        return TrangKetQua.tu(bangKeRepository.timKiem(ds, ky, tk,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "ky").and(Sort.by("hoDan.maHo")))), b -> sangDTO(b, false));
    }

    // ------------------------------------------------------------------ US-013: lập dự thảo

    @Transactional
    public KyThuDTO taoDuThao(String thang, Long nguoiThucHienId) {
        YearMonth ym = docThang(thang);
        YearMonth toiDa = YearMonth.now().plusMonths(1);
        if (ym.isAfter(toiDa)) {
            throw LoiNghiepVu.duLieuSai("thang", "Chỉ lập kỳ thu đến tháng " + toiDa.format(HIEN_THI) + " (tháng kế tiếp tháng hiện tại).");
        }
        LocalDate dauKy = ym.atDay(1);
        List<LoaiPhi> dsLoai = loaiPhiRepository.findAll(Sort.by("id"));
        if (dsLoai.isEmpty()) {
            throw LoiNghiepVu.xungDot("CHUA_CO_LOAI_PHI", "Chưa có loại phí bắt buộc nào để lập kỳ thu.");
        }
        Map<Long, BangKeThu> hienCo = new HashMap<>();
        bangKeRepository.theoKy(dauKy).forEach(b -> hienCo.put(b.getHoDan().getId(), b));

        int soMoi = 0, soTinhLai = 0, soGiuNguyen = 0, soLoi = 0;
        List<HoDan> dsHo = hoHieuLucTai(dauKy);
        // Dự thảo của hộ không còn hiệu lực tại ngày 1 (ví dụ ngừng hiệu lực sau khi lập) thì bỏ
        hienCo.values().stream()
                .filter(b -> b.getTrangThai() == TrangThaiBangKe.DU_THAO && dsHo.stream().noneMatch(h -> h.getId().equals(b.getHoDan().getId())))
                .forEach(bangKeRepository::delete);
        bangKeRepository.flush(); // xóa trước khi thêm để không vướng UNIQUE (can_ho_id, ky) – LG-22
        Map<Long, String> chongLan = loiTrungCan(dauKy, dsHo);
        for (HoDan h : dsHo) {
            BangKeThu b = hienCo.get(h.getId());
            if (b != null && b.getTrangThai() != TrangThaiBangKe.DU_THAO) {
                soGiuNguyen++; // AC-013C: kỳ đã phát hành của hộ này không sinh thêm, không đổi số tiền
                continue;
            }
            KetQuaTinh kq = tinh(h, dauKy, dsLoai);
            if (chongLan.containsKey(h.getId())) kq.loi.add(chongLan.get(h.getId()));
            if (!kq.loi.isEmpty()) {
                soLoi++;
                if (b != null) { bangKeRepository.delete(b); bangKeRepository.flush(); } // dự thảo cũ không còn đủ dữ liệu thì không giữ để phát hành nhầm
                continue;
            }
            if (b == null) {
                b = new BangKeThu();
                b.setHoDan(h);
                b.setCanHo(h.getCanHo());
                b.setKy(dauKy);
                soMoi++;
            } else {
                soTinhLai++;
            }
            b.setNguoiLapId(nguoiThucHienId);
            ganDong(b, kq);
            bangKeRepository.save(b);
        }
        nhatKyService.ghi(nguoiThucHienId, "LAP_DU_THAO_KY_THU", "KY_THU", null,
                "Lập dự thảo kỳ " + ym.format(HIEN_THI) + ": " + soMoi + " mới, " + soTinhLai + " tính lại, "
                        + soGiuNguyen + " đã phát hành giữ nguyên, " + soLoi + " hộ lỗi dữ liệu");
        String tb = "Đã lập xong bảng kê dự thảo cho kỳ " + ym.format(HIEN_THI) + "."
                + (soGiuNguyen > 0 ? " " + soGiuNguyen + " hộ đã phát hành được giữ nguyên." : "")
                + (soLoi > 0 ? " Phát hiện " + soLoi + " hộ thiếu dữ liệu diện tích hoặc đơn giá. Các hộ này sẽ bị chặn phát hành cho đến khi bổ sung đủ." : "");
        return dungKyThu(ym, tb);
    }

    // ------------------------------------------------------------------ US-014: phát hành

    @Transactional
    public PhatHanhDTO phatHanh(String thang, LocalDate hanNop, Long nguoiThucHienId) {
        YearMonth ym = docThang(thang);
        if (hanNop == null) {
            throw LoiNghiepVu.duLieuSai("hanNop", "Vui lòng chọn ngày hạn nộp tiền trước khi phát hành.");
        }
        if (hanNop.isBefore(LocalDate.now())) {
            throw LoiNghiepVu.duLieuSai("hanNop", "Hạn nộp không được trước ngày phát hành (hôm nay).");
        }
        LocalDate dauKy = ym.atDay(1);
        List<LoaiPhi> dsLoai = loaiPhiRepository.findAll(Sort.by("id"));
        List<BangKeThu> duThao = bangKeRepository.khoaTheoKyVaTrangThai(dauKy, TrangThaiBangKe.DU_THAO);
        List<KyThuDTO.HoLoi> biChan = new ArrayList<>(hoLoi(dauKy, dsLoai, duThao));
        Map<Long, String> chongLanKhiPhatHanh = loiTrungCan(dauKy, hoHieuLucTai(dauKy));
        List<String> ma = new ArrayList<>();
        BigDecimal tong = BigDecimal.ZERO;
        LocalDateTime luc = LocalDateTime.now();
        for (BangKeThu b : duThao) {
            // Kiểm tra lại ngay lúc phát hành: dữ liệu đổi sau khi lập dự thảo thì tính theo dữ liệu mới nhất tại ngày 1 (AC-014B)
            KetQuaTinh kq = tinh(b.getHoDan(), dauKy, dsLoai);
            String trungCan = chongLanKhiPhatHanh.get(b.getHoDan().getId());
            if (trungCan != null) kq.loi.add(trungCan);
            if (!kq.loi.isEmpty()) {
                biChan.add(new KyThuDTO.HoLoi(b.getHoDan().getId(), b.getHoDan().getMaHo(), b.getHoDan().getCanHo().getMaCanHo(),
                        b.getHoDan().getTenChuHo(), kq.loi));
                continue;
            }
            ganDong(b, kq);
            b.setMaBangKe("BK-" + ym.format(MA_THANG) + "-" + b.getHoDan().getMaHo());
            b.setTrangThai(TrangThaiBangKe.DA_PHAT_HANH);
            b.setHanNop(hanNop);
            b.setThoiDiemPhatHanh(luc);
            b.setNguoiPhatHanhId(nguoiThucHienId);
            ma.add(b.getMaBangKe());
            tong = tong.add(b.getTongTien());
        }
        if (ma.isEmpty()) {
            String tb = biChan.isEmpty()
                    ? "Kỳ " + ym.format(HIEN_THI) + " chưa có bảng kê dự thảo nào để phát hành. Hãy tạo bảng kê dự thảo trước."
                    : "Không phát hành được: " + biChan.size() + " hộ còn thiếu dữ liệu diện tích hoặc đơn giá, không có bảng kê hợp lệ nào.";
            throw new LoiNghiepVu(HttpStatus.CONFLICT, "KHONG_CO_BANG_KE_HOP_LE", tb);
        }
        bangKeRepository.flush();
        nhatKyService.ghi(nguoiThucHienId, "PHAT_HANH_KY_THU", "KY_THU", null,
                "Phát hành " + ma.size() + " thông báo kỳ " + ym.format(HIEN_THI) + ", tổng " + tong.toPlainString()
                        + " đ, hạn nộp " + DinhDang.ngay(hanNop) + (biChan.isEmpty() ? "" : "; chặn " + biChan.size() + " hộ lỗi dữ liệu"));
        String tb = "Đã phát hành thành công " + ma.size() + " thông báo thu phí kỳ " + ym.format(HIEN_THI) + "."
                + (biChan.isEmpty() ? "" : " " + biChan.size() + " hộ lỗi dữ liệu không được phát hành.");
        return new PhatHanhDTO(ym.format(DINH_DANG_THANG), hanNop, ma.size(), tong, ma, biChan, tb);
    }

    // ------------------------------------------------------------------ tính phí

    private record KetQuaTinh(BigDecimal dienTich, List<DongPhaiThu> dong, List<String> loi) {
    }

    /** Tính các dòng phải thu của một hộ tại ngày 1 của kỳ; trả lỗi theo hộ, không thay dữ liệu thiếu bằng 0. */
    KetQuaTinh tinh(HoDan h, LocalDate dauKy, List<LoaiPhi> dsLoai) {
        List<String> loi = new ArrayList<>();
        Optional<DienTichCanHo> dt = dienTichRepository.findByCanHoIdOrderByTuNgayDesc(h.getCanHo().getId()).stream()
                .filter(d -> d.hieuLucTai(dauKy)).findFirst();
        boolean canDienTich = dsLoai.stream().anyMatch(l -> l.getCachTinh() == CachTinhPhi.THEO_M2);
        if (canDienTich && dt.isEmpty()) {
            loi.add("Thiếu diện tích tính phí của căn " + h.getCanHo().getMaCanHo() + " tại " + hienThi(dauKy) + ".");
        }
        List<DongPhaiThu> dong = new ArrayList<>();
        for (LoaiPhi l : dsLoai) {
            Optional<BieuPhi> bp = bieuPhiService.apDung(l.getId(), dauKy);
            if (bp.isEmpty()) {
                loi.add("Chưa có đơn giá " + l.getTen() + " áp dụng tại " + hienThi(dauKy) + ".");
                continue;
            }
            if (l.getCachTinh() == CachTinhPhi.THEO_M2 && dt.isEmpty()) continue;
            DongPhaiThu d = new DongPhaiThu();
            d.setLoaiPhi(l);
            d.setBieuPhi(bp.get());
            d.setDonGia(bp.get().getDonGia());
            BigDecimal chuaLamTron;
            if (l.getCachTinh() == CachTinhPhi.THEO_M2) {
                d.setDienTich(dt.get().getDienTich());
                chuaLamTron = dt.get().getDienTich().multiply(bp.get().getDonGia());
            } else {
                chuaLamTron = bp.get().getDonGia();
            }
            d.setSoTienChuaLamTron(chuaLamTron.setScale(4, RoundingMode.HALF_UP));
            d.setSoTien(chuaLamTron.setScale(0, RoundingMode.HALF_UP));
            dong.add(d);
        }
        return new KetQuaTinh(dt.map(DienTichCanHo::getDienTich).orElse(null), dong, loi);
    }

    private void ganDong(BangKeThu b, KetQuaTinh kq) {
        // Cập nhật tại chỗ theo loại phí để không vi phạm UNIQUE (bang_ke_id, loai_phi_id) khi tính lại
        Map<Long, DongPhaiThu> cu = new HashMap<>();
        b.getDong().forEach(d -> cu.put(d.getLoaiPhi().getId(), d));
        List<Long> giu = new ArrayList<>();
        BigDecimal tong = BigDecimal.ZERO;
        for (DongPhaiThu moi : kq.dong) {
            DongPhaiThu d = cu.get(moi.getLoaiPhi().getId());
            if (d == null) {
                d = moi;
                d.setBangKe(b);
                b.getDong().add(d);
            } else {
                d.setBieuPhi(moi.getBieuPhi());
                d.setDienTich(moi.getDienTich());
                d.setDonGia(moi.getDonGia());
                d.setSoTienChuaLamTron(moi.getSoTienChuaLamTron());
                d.setSoTien(moi.getSoTien());
            }
            giu.add(moi.getLoaiPhi().getId());
            tong = tong.add(moi.getSoTien());
        }
        b.getDong().removeIf(d -> !giu.contains(d.getLoaiPhi().getId()));
        b.setDienTich(kq.dienTich);
        b.setTongTien(tong);
    }

    List<HoDan> hoHieuLucTai(LocalDate ngay) {
        return hoDanRepository.findAll(Sort.by("maHo")).stream()
                .filter(h -> !h.getNgayBatDau().isAfter(ngay))
                .filter(h -> h.getTrangThai() == TrangThaiHieuLuc.HIEU_LUC || (h.getNgayNgung() != null && h.getNgayNgung().isAfter(ngay)))
                .toList();
    }

    /**
     * LG-22 (Sprint 5): một căn chỉ được một thông báo phí mỗi kỳ. Nếu dữ liệu cũ (trước khi sửa LG-10) còn hai hộ cùng cư trú
     * tại ngày 1 của kỳ ở một căn, cả hai hộ bị đưa vào danh sách lỗi thay vì sinh hai bảng kê; bảng kê đã phát hành của căn
     * được giữ và hộ còn lại bị chặn. Trả về hoDanId → lý do.
     */
    Map<Long, String> loiTrungCan(LocalDate dauKy, List<HoDan> dsHo) {
        Map<Long, List<HoDan>> theoCan = new HashMap<>();
        dsHo.forEach(h -> theoCan.computeIfAbsent(h.getCanHo().getId(), k -> new ArrayList<>()).add(h));
        Map<Long, BangKeThu> daCoTheoCan = new HashMap<>();
        bangKeRepository.theoKy(dauKy).forEach(b -> daCoTheoCan.put(b.getCanHo().getId(), b));
        Map<Long, String> kq = new HashMap<>();
        for (List<HoDan> ds : theoCan.values()) {
            if (ds.size() < 2) continue;
            HoDan dau = ds.get(0);
            BangKeThu daCo = daCoTheoCan.get(dau.getCanHo().getId());
            String maCacHo = ds.stream().map(HoDan::getMaHo).sorted().reduce((a, b) -> a + ", " + b).orElse("");
            for (HoDan h : ds) {
                if (daCo != null && daCo.getTrangThai() != TrangThaiBangKe.DU_THAO && daCo.getHoDan().getId().equals(h.getId())) continue;
                kq.put(h.getId(), "Căn " + h.getCanHo().getMaCanHo() + " có " + ds.size() + " hộ cùng cư trú tại " + hienThi(dauKy)
                        + " (" + maCacHo + "). Một căn chỉ được một thông báo phí mỗi kỳ: sửa ngày ngừng/ngày bắt đầu của hộ trước khi lập kỳ.");
            }
        }
        return kq;
    }

    /** Hộ hiệu lực tại ngày 1 nhưng chưa có bảng kê và không tính được (Tab lỗi). */
    private List<KyThuDTO.HoLoi> hoLoi(LocalDate dauKy, List<LoaiPhi> dsLoai, List<BangKeThu> daCo) {
        List<Long> coBangKe = new ArrayList<>();
        daCo.forEach(b -> coBangKe.add(b.getHoDan().getId()));
        bangKeRepository.theoKy(dauKy).forEach(b -> coBangKe.add(b.getHoDan().getId()));
        List<KyThuDTO.HoLoi> kq = new ArrayList<>();
        List<HoDan> dsHo = hoHieuLucTai(dauKy);
        Map<Long, String> chongLan = loiTrungCan(dauKy, dsHo);
        for (HoDan h : dsHo) {
            if (coBangKe.contains(h.getId())) continue;
            KetQuaTinh t = tinh(h, dauKy, dsLoai);
            if (chongLan.containsKey(h.getId())) t.loi.add(chongLan.get(h.getId()));
            if (!t.loi.isEmpty()) {
                kq.add(new KyThuDTO.HoLoi(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), h.getTenChuHo(), t.loi));
            }
        }
        return kq;
    }

    private KyThuDTO dungKyThu(YearMonth ym, String thongBao) {
        LocalDate dauKy = ym.atDay(1);
        List<BangKeThu> ds = bangKeRepository.theoKy(dauKy);
        List<LoaiPhi> dsLoai = loaiPhiRepository.findAll(Sort.by("id"));
        List<KyThuDTO.HoLoi> loi = dsLoai.isEmpty() ? List.of() : hoLoi(dauKy, dsLoai, List.of());
        int duThao = 0, phatHanh = 0, daNop = 0;
        BigDecimal tongDuThao = BigDecimal.ZERO, tongPhatHanh = BigDecimal.ZERO;
        for (BangKeThu b : ds) {
            switch (b.getTrangThai()) {
                case DU_THAO -> { duThao++; tongDuThao = tongDuThao.add(b.getTongTien()); }
                case DA_PHAT_HANH -> { phatHanh++; tongPhatHanh = tongPhatHanh.add(b.getTongTien()); }
                case DA_NOP -> { daNop++; tongPhatHanh = tongPhatHanh.add(b.getTongTien()); }
            }
        }
        String tt = ds.isEmpty() ? "CHUA_LAP" : (phatHanh + daNop == 0) ? "DU_THAO" : duThao > 0 || !loi.isEmpty() ? "PHAT_HANH_MOT_PHAN" : "DA_PHAT_HANH";
        String tb = thongBao;
        if (tb == null) {
            if (ds.isEmpty() && loi.isEmpty()) tb = "Không có dữ liệu hộ hợp lệ trong kỳ này.";
            else if (ds.isEmpty()) tb = "Kỳ " + ym.format(HIEN_THI) + " chưa có bảng kê. Bấm Tạo bảng kê dự thảo.";
        }
        List<BangKeDTO> dsDto = ds.stream().sorted(Comparator.comparing(b -> b.getHoDan().getMaHo())).map(b -> sangDTO(b, true)).toList();
        return new KyThuDTO(ym.format(DINH_DANG_THANG), dauKy, tt, hoHieuLucTai(dauKy).size(), duThao, phatHanh, daNop,
                tongDuThao, tongPhatHanh, dsDto, loi, tb);
    }

    BangKeDTO sangDTO(BangKeThu b, boolean kemDong) {
        boolean daNop = b.getTrangThai() == TrangThaiBangKe.DA_NOP;
        String hienThi = switch (b.getTrangThai()) {
            case DU_THAO -> "DU_THAO";
            case DA_NOP -> "DA_NOP";
            case DA_PHAT_HANH -> b.getHanNop() != null && LocalDate.now().isAfter(b.getHanNop()) ? "QUA_HAN" : "CHUA_NOP";
        };
        String soPhieu = null;
        if (daNop) {
            soPhieu = giaoDichRepository.findByBangKeId(b.getId())
                    .flatMap(g -> phieuThuRepository.findByGiaoDichThuPhiId(g.getId())).map(p -> p.getSoPhieu()).orElse(null);
        }
        BigDecimal daThu = daNop ? b.getTongTien() : BigDecimal.ZERO;
        List<BangKeDTO.Dong> dong = !kemDong ? List.of() : b.getDong().stream().map(d -> new BangKeDTO.Dong(d.getId(),
                d.getLoaiPhi().getId(), d.getLoaiPhi().getMa(), d.getLoaiPhi().getTen(), d.getLoaiPhi().getCachTinh().name(),
                d.getBieuPhi().getId(), d.getDienTich(), d.getDonGia(), d.getSoTienChuaLamTron(), d.getSoTien(),
                daNop ? d.getSoTien() : BigDecimal.ZERO, daNop ? BigDecimal.ZERO : d.getSoTien(), congThuc(d))).toList();
        return new BangKeDTO(b.getId(), b.getMaBangKe(), b.getKy().format(DINH_DANG_THANG), b.getKy(), b.getTrangThai().name(), hienThi,
                b.getHoDan().getId(), b.getHoDan().getMaHo(), b.getHoDan().getCanHo().getMaCanHo(), b.getHoDan().getTenChuHo(),
                b.getDienTich(), b.getTongTien(), daThu, b.getTongTien().subtract(daThu), b.getHanNop(), b.getThoiDiemPhatHanh(),
                soPhieu, dong);
    }

    private static String congThuc(DongPhaiThu d) {
        String gia = d.getDonGia().stripTrailingZeros().toPlainString();
        if (d.getDienTich() == null) return gia + " đ/hộ";
        return d.getDienTich().stripTrailingZeros().toPlainString() + " m² × " + gia + " đ/m² = "
                + d.getSoTienChuaLamTron().stripTrailingZeros().toPlainString() + " → " + d.getSoTien().toPlainString() + " đ";
    }

    static YearMonth docThang(String thang) {
        if (thang == null || !thang.matches("^\\d{4}-(0[1-9]|1[0-2])$")) {
            throw LoiNghiepVu.duLieuSai("thang", "Kỳ thu phải có dạng yyyy-MM, ví dụ 2026-12.");
        }
        try {
            return YearMonth.parse(thang, DINH_DANG_THANG);
        } catch (DateTimeParseException e) {
            throw LoiNghiepVu.duLieuSai("thang", "Kỳ thu phải có dạng yyyy-MM, ví dụ 2026-12.");
        }
    }

    private static String hienThi(LocalDate d) {
        return d.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
}
