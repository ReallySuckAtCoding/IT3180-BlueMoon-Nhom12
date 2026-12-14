package com.bluemoon.controller;

import com.bluemoon.dto.*;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.NhanKhauService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Nhân khẩu (BM-US-007)")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class NhanKhauController {

    private final NhanKhauService service;

    @Operation(summary = "Tìm nhân khẩu theo tên/mã/CCCD; lọc theo hộ và trạng thái cư trú tại ngày (mặc định hôm nay)")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping("/nhan-khau")
    public TrangKetQua<NhanKhauDTO> danhSach(@RequestParam(required = false) String tuKhoa,
                                             @RequestParam(required = false) Long hoDanId,
                                             @RequestParam(required = false) Boolean dangCuTru,
                                             @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return service.timKiem(tuKhoa, hoDanId, dangCuTru, ngay, page, size);
    }

    @Operation(summary = "Chi tiết nhân khẩu: lịch sử cư trú, biến động, tạm trú/tạm vắng, nhật ký")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping("/nhan-khau/{id}")
    public NhanKhauDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Thêm nhân khẩu gắn hộ (AC-007A/B)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping("/nhan-khau")
    @ResponseStatus(HttpStatus.CREATED)
    public NhanKhauDTO tao(@Valid @RequestBody NhanKhauRequest req) {
        return service.tao(req, BaoMat.idHienTai());
    }

    @Operation(summary = "Sửa hồ sơ nhân khẩu, ghi nhật ký, không đổi lịch sử cư trú (AC-007C)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/nhan-khau/{id}")
    public NhanKhauDTO capNhat(@PathVariable Long id, @Valid @RequestBody CapNhatNhanKhauRequest req) {
        return service.capNhat(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Thành viên hộ tại ngày D (AC-008C)")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping("/ho-dan/{id}/nhan-khau")
    public NhanKhauDTO.DanhSachHoTaiNgayDTO thanhVienHo(@PathVariable Long id,
                                                       @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return service.thanhVienHoTai(id, ngay);
    }
}
