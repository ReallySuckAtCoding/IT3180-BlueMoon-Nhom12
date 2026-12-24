package com.bluemoon.service;

import com.bluemoon.dto.*;
import com.bluemoon.exception.LoiNghiepVu;
import com.bluemoon.model.*;
import com.bluemoon.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * BM-US-007 Quản lý nhân khẩu: AC-007A (thêm gắn hộ, hiện ngay trong danh sách),
 * AC-007B (thiếu trường/trùng định danh bị chặn), AC-007C (sửa có nhật ký, không chạm lịch sử cư trú).
 */
@Service
@RequiredArgsConstructor
public class NhanKhauService {

    private final NhanKhauRepository nhanKhauRepository;
    private final CuTruRepository cuTruRepository;
    private final HoDanRepository hoDanRepository;
    private final BienDongNhanKhauRepository bienDongRepository;
    private final TamTruTamVangRepository tamTruRepository;
    private final NhatKyHoatDongRepository nhatKyRepository;
    private final NhatKyService nhatKyService;

    @Transactional(readOnly = true)
    public TrangKetQua<NhanKhauDTO> timKiem(String tuKhoa, Long hoDanId, Boolean dangCuTru, LocalDate ngay,
                                            int page, int size) {
        NguoiDungService.kiemTraPhanTrang(page, size);
        String tk = com.bluemoon.repository.TimKiemLike.thoat(tuKhoa); // LG-16: % và _ tìm đúng nghĩa đen
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        return TrangKetQua.tu(nhanKhauRepository.timKiem(tk, hoDanId, dangCuTru, d,
                PageRequest.of(page, size, Sort.by("hoTen").and(Sort.by("id")))), n -> sangDTO(n, false));
    }

    @Transactional(readOnly = true)
    public NhanKhauDTO chiTiet(Long id) {
        return sangDTO(tim(id), true);
    }

    @Transactional
    public NhanKhauDTO tao(NhanKhauRequest req, Long nguoiThucHienId) {
        HoDan h = hoDanRepository.findById(req.hoDanId())
                .orElseThrow(() -> LoiNghiepVu.duLieuSai("hoDanId", "Hộ không tồn tại."));
        if (h.getTrangThai() != TrangThaiHieuLuc.HIEU_LUC) {
            throw LoiNghiepVu.xungDotTruong("HO_DAN_DA_NGUNG", "hoDanId", "Hộ " + h.getMaHo() + " đã ngừng hiệu lực.");
        }
        kiemTraNgay(req.ngaySinh(), req.ngayGhiNhan());
        if (req.ngayGhiNhan().isBefore(h.getNgayBatDau())) {
            throw LoiNghiepVu.duLieuSai("ngayGhiNhan",
                    "Ngày ghi nhận không được trước ngày bắt đầu của hộ (" + DinhDang.ngay(h.getNgayBatDau()) + ").");
        }
        String dinhDanh = NguoiDungService.rongThanhNull(req.soDinhDanh());
        if (dinhDanh != null && nhanKhauRepository.existsBySoDinhDanh(dinhDanh)) {
            throw LoiNghiepVu.xungDotTruong("DINH_DANH_DA_TON_TAI", "soDinhDanh",
                    "Số định danh " + dinhDanh + " đã thuộc một nhân khẩu khác.");
        }
        if (req.quanHe() == QuanHeChuHo.CHU_HO) {
            BienDongService.chanHaiChuHo(cuTruRepository, h, -1L, req.ngayGhiNhan());
        }
        NhanKhau n = new NhanKhau();
        n.setHoTen(req.hoTen().trim());
        n.setNgaySinh(req.ngaySinh());
        n.setGioiTinh(req.gioiTinh());
        n.setSoDinhDanh(dinhDanh);
        n.setNgheNghiep(NguoiDungService.rongThanhNull(req.ngheNghiep()));
        n.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        n.setNgayGhiNhan(req.ngayGhiNhan());
        n = nhanKhauRepository.save(n);
        n.setMaNhanKhau(String.format("NK%05d", n.getId()));

        CuTru c = new CuTru();
        c.setNhanKhau(n);
        c.setHoDan(h);
        c.setQuanHe(req.quanHe());
        c.setTuNgay(req.ngayGhiNhan());
        cuTruRepository.save(c);

        BienDongNhanKhau b = new BienDongNhanKhau();
        b.setNhanKhau(n);
        b.setLoai(LoaiBienDong.GHI_NHAN_BAN_DAU);
        b.setNgayHieuLuc(req.ngayGhiNhan());
        b.setHoMoi(h);
        b.setQuanHeMoi(req.quanHe());
        b.setLyDo("Thêm nhân khẩu vào hộ");
        b.setNguoiGhiId(nguoiThucHienId);
        bienDongRepository.save(b);

        nhatKyService.ghi(nguoiThucHienId, "TAO_NHAN_KHAU", "NHAN_KHAU", n.getId(),
                "Thêm nhân khẩu " + n.getMaNhanKhau() + " " + n.getHoTen() + " vào hộ " + h.getMaHo()
                        + " (" + req.quanHe().getTen() + ") từ " + DinhDang.ngay(req.ngayGhiNhan()));
        return sangDTO(n, true);
    }

    @Transactional
    public NhanKhauDTO capNhat(Long id, CapNhatNhanKhauRequest req, Long nguoiThucHienId) {
        NhanKhau n = tim(id);
        kiemTraNgay(req.ngaySinh(), n.getNgayGhiNhan());
        String dinhDanh = NguoiDungService.rongThanhNull(req.soDinhDanh());
        if (dinhDanh != null && nhanKhauRepository.existsBySoDinhDanhAndIdNot(dinhDanh, id)) {
            throw LoiNghiepVu.xungDotTruong("DINH_DANH_DA_TON_TAI", "soDinhDanh",
                    "Số định danh " + dinhDanh + " đã thuộc một nhân khẩu khác.");
        }
        List<String> thayDoi = new ArrayList<>();
        ghiKhac(thayDoi, "họ tên", n.getHoTen(), req.hoTen().trim());
        ghiKhac(thayDoi, "ngày sinh", n.getNgaySinh(), req.ngaySinh());
        ghiKhac(thayDoi, "giới tính", n.getGioiTinh(), req.gioiTinh());
        ghiKhac(thayDoi, "số định danh", n.getSoDinhDanh(), dinhDanh);
        ghiKhac(thayDoi, "nghề nghiệp", n.getNgheNghiep(), NguoiDungService.rongThanhNull(req.ngheNghiep()));
        ghiKhac(thayDoi, "ghi chú", n.getGhiChu(), NguoiDungService.rongThanhNull(req.ghiChu()));
        n.setHoTen(req.hoTen().trim());
        n.setNgaySinh(req.ngaySinh());
        n.setGioiTinh(req.gioiTinh());
        n.setSoDinhDanh(dinhDanh);
        n.setNgheNghiep(NguoiDungService.rongThanhNull(req.ngheNghiep()));
        n.setGhiChu(NguoiDungService.rongThanhNull(req.ghiChu()));
        nhatKyService.ghi(nguoiThucHienId, "SUA_NHAN_KHAU", "NHAN_KHAU", n.getId(),
                "Sửa nhân khẩu " + n.getMaNhanKhau() + (thayDoi.isEmpty() ? ": không đổi" : ": " + String.join("; ", thayDoi)));
        return sangDTO(n, true);
    }

    /** GET /ho-dan/{id}/nhan-khau?ngay=D – thành viên hộ tại ngày D (AC-008C). */
    @Transactional(readOnly = true)
    public NhanKhauDTO.DanhSachHoTaiNgayDTO thanhVienHoTai(Long hoDanId, LocalDate ngay) {
        HoDan h = hoDanRepository.findById(hoDanId).orElseThrow(() -> LoiNghiepVu.khongTimThay("hộ dân"));
        LocalDate d = ngay == null ? LocalDate.now() : ngay;
        List<NhanKhauDTO.ThanhVienHoDTO> ds = cuTruRepository.thanhVienTai(hoDanId, d).stream()
                .map(c -> new NhanKhauDTO.ThanhVienHoDTO(c.getNhanKhau().getId(), c.getNhanKhau().getMaNhanKhau(),
                        c.getNhanKhau().getHoTen(), c.getNhanKhau().getNgaySinh(), c.getNhanKhau().getGioiTinh(),
                        c.getQuanHe(), c.getTuNgay(), c.getDenNgay()))
                .toList();
        return new NhanKhauDTO.DanhSachHoTaiNgayDTO(h.getId(), h.getMaHo(), h.getCanHo().getMaCanHo(), d, ds);
    }

    NhanKhau tim(Long id) {
        return nhanKhauRepository.findById(id).orElseThrow(() -> LoiNghiepVu.khongTimThay("nhân khẩu"));
    }

    private static void kiemTraNgay(LocalDate ngaySinh, LocalDate ngayGhiNhan) {
        if (ngaySinh.isAfter(ngayGhiNhan)) {
            throw LoiNghiepVu.duLieuSai("ngaySinh", "Ngày sinh không được sau ngày ghi nhận.");
        }
        if (ngaySinh.isAfter(LocalDate.now())) {
            throw LoiNghiepVu.duLieuSai("ngaySinh", "Ngày sinh không được sau ngày hôm nay.");
        }
        if (ngaySinh.isBefore(LocalDate.of(1900, 1, 1))) {
            throw LoiNghiepVu.duLieuSai("ngaySinh", "Ngày sinh không hợp lệ.");
        }
    }

    private static void ghiKhac(List<String> ds, String ten, Object truoc, Object sau) {
        if (!Objects.equals(truoc, sau)) {
            ds.add(ten + " " + (truoc == null ? "(trống)" : truoc) + " → " + (sau == null ? "(trống)" : sau));
        }
    }

    NhanKhauDTO sangDTO(NhanKhau n, boolean chiTiet) {
        LocalDate homNay = LocalDate.now();
        List<CuTru> lichSu = cuTruRepository.findByNhanKhauIdOrderByTuNgayAsc(n.getId());
        Optional<CuTru> hienTai = lichSu.stream().filter(c -> c.hieuLucTai(homNay)).findFirst();
        List<TamTruTamVang> ttv = tamTruRepository.findByNhanKhauIdOrderByTuNgayDesc(n.getId());
        String ttvHienTai = ttv.stream().filter(t -> t.hieuLucTai(homNay)).map(t -> t.getLoai().name())
                .findFirst().orElse(null);
        String trangThai = hienTai.isPresent() ? "DANG_CU_TRU"
                : lichSu.stream().anyMatch(c -> c.getTuNgay().isAfter(homNay)) ? "SAP_CU_TRU" : "KHONG_CU_TRU";
        CuTru c = hienTai.orElse(null);
        return new NhanKhauDTO(n.getId(), n.getMaNhanKhau(), n.getHoTen(), n.getNgaySinh(), n.getGioiTinh(),
                n.getSoDinhDanh(), n.getNgheNghiep(), n.getGhiChu(), n.getNgayGhiNhan(),
                c == null ? null : c.getHoDan().getId(), c == null ? null : c.getHoDan().getMaHo(),
                c == null ? null : c.getHoDan().getCanHo().getMaCanHo(), c == null ? null : c.getQuanHe(),
                c == null ? null : c.getTuNgay(), trangThai, ttvHienTai,
                chiTiet ? lichSu.stream().map(x -> new NhanKhauDTO.CuTruDTO(x.getId(), x.getHoDan().getId(),
                        x.getHoDan().getMaHo(), x.getHoDan().getCanHo().getMaCanHo(), x.getQuanHe(), x.getTuNgay(),
                        x.getDenNgay())).toList() : null,
                chiTiet ? bienDongRepository.findByNhanKhauIdOrderByNgayHieuLucDescIdDesc(n.getId()).stream()
                        .map(BienDongDTO::tu).toList() : null,
                chiTiet ? ttv.stream().map(t -> TamTruTamVangDTO.tu(t, homNay)).toList() : null,
                chiTiet ? nhatKyRepository.findByDoiTuongAndDoiTuongIdOrderByThoiGianDescIdDesc("NHAN_KHAU", n.getId()).stream()
                        .map(k -> new HoDanDTO.NhatKyDTO(k.getHanhDong(), k.getNoiDung(), k.getThoiGian())).toList()
                        : null);
    }
}
