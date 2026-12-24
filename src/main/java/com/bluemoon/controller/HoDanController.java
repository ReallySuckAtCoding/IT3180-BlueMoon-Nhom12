package com.bluemoon.controller;

import com.bluemoon.service.DinhDang;
import com.bluemoon.service.kiemtoan.KiemToanService;

import com.bluemoon.dto.*;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.HoDanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Hộ dân (BM-US-006)")
@RestController
@RequestMapping("/api/v1/ho-dan")
@RequiredArgsConstructor
public class HoDanController {

    private final HoDanService service;
    private final KiemToanService kiemToan; // Sprint 5: audit log

    private static KiemToanService.DoiTuong ho(HoDanDTO h, String moTa) {
        return KiemToanService.DoiTuong.cua(h.id(), h.maHo(), moTa);
    }

    @Operation(summary = "Tìm hộ theo mã hộ, mã căn hoặc tên chủ hộ; phân trang")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping
    public TrangKetQua<HoDanDTO> danhSach(@RequestParam(required = false) String tuKhoa,
                                          @RequestParam(required = false) TrangThaiHieuLuc trangThai,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return service.timKiem(tuKhoa, trangThai, page, size);
    }

    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping("/{id}")
    public HoDanDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Tạo hộ gắn với một căn hộ còn trống (AC-006A/B, QD-05)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HoDanDTO tao(@Valid @RequestBody HoDanRequest req) {
        return kiemToan.thucHien("TAO_HO_DAN", "HO_DAN", KiemToanService.DoiTuong.cua(null, req.maHo(), "Tạo hộ " + req.maHo()),
                () -> service.tao(req, BaoMat.idHienTai()),
                h -> ho(h, "Tạo hộ " + h.maHo() + " tại căn " + h.maCanHo() + ", bắt đầu " + DinhDang.ngay(h.ngayBatDau())));
    }

    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}")
    public HoDanDTO capNhat(@PathVariable Long id, @Valid @RequestBody CapNhatHoDanRequest req) {
        // Ghi tên trường bị đổi, không ghi giá trị số điện thoại (dữ liệu cá nhân)
        HoDanDTO truoc;
        try { truoc = service.chiTiet(id); } catch (RuntimeException e) { truoc = null; }
        String ma = truoc == null ? null : truoc.maHo();
        java.util.List<String> doi = new java.util.ArrayList<>();
        if (truoc != null && !java.util.Objects.equals(truoc.tenChuHo(), req.tenChuHo() == null ? null : req.tenChuHo().trim())) doi.add("tên chủ hộ");
        if (truoc != null && !java.util.Objects.equals(truoc.soDienThoai(), req.soDienThoai() == null || req.soDienThoai().isBlank() ? null : req.soDienThoai())) doi.add("số điện thoại");
        String moTa = "Sửa thông tin hộ " + (ma == null ? "#" + id : ma) + (doi.isEmpty() ? " (không đổi trường nào)" : ": đổi " + String.join(", ", doi));
        return kiemToan.thucHien("SUA_HO_DAN", "HO_DAN", KiemToanService.DoiTuong.cua(id, ma, moTa),
                () -> service.capNhat(id, req, BaoMat.idHienTai()), h -> ho(h, moTa));
    }

    @Operation(summary = "Ngừng hiệu lực hộ thay cho xóa (AC-006D)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}/ngung-hieu-luc")
    public HoDanDTO ngungHieuLuc(@PathVariable Long id, @Valid @RequestBody NgungHieuLucRequest req) {
        String moTa = "Ngừng hiệu lực hộ từ " + DinhDang.ngay(req.ngayNgung());
        return kiemToan.thucHien("NGUNG_HO_DAN", "HO_DAN", KiemToanService.DoiTuong.cua(id, null, moTa),
                () -> service.ngungHieuLuc(id, req, BaoMat.idHienTai()), h -> ho(h, "Ngừng hiệu lực hộ " + h.maHo() + " từ " + DinhDang.ngay(h.ngayNgung())));
    }

    @Operation(summary = "Xóa vật lý luôn bị từ chối 409 KHONG_XOA_VAT_LY (AC-006D)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @DeleteMapping("/{id}")
    public void xoa(@PathVariable Long id) {
        kiemToan.thucHien("XOA_HO_DAN", "HO_DAN", KiemToanService.DoiTuong.cua(id, null, "Yêu cầu xóa hộ"),
                () -> { service.xoa(id); return null; }, x -> KiemToanService.DoiTuong.cua(id, null, "Yêu cầu xóa hộ"));
    }
}
