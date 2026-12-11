package com.bluemoon.controller;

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
        return service.tao(req, BaoMat.idHienTai());
    }

    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}")
    public HoDanDTO capNhat(@PathVariable Long id, @Valid @RequestBody CapNhatHoDanRequest req) {
        return service.capNhat(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Ngừng hiệu lực hộ thay cho xóa (AC-006D)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}/ngung-hieu-luc")
    public HoDanDTO ngungHieuLuc(@PathVariable Long id, @Valid @RequestBody NgungHieuLucRequest req) {
        return service.ngungHieuLuc(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Xóa vật lý luôn bị từ chối 409 KHONG_XOA_VAT_LY (AC-006D)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @DeleteMapping("/{id}")
    public void xoa(@PathVariable Long id) {
        service.xoa(id);
    }
}
