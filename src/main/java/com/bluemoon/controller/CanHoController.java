package com.bluemoon.controller;

import com.bluemoon.dto.*;
import com.bluemoon.model.TrangThaiHieuLuc;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.CanHoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Căn hộ (BM-US-006)")
@RestController
@RequestMapping("/api/v1/can-ho")
@RequiredArgsConstructor
public class CanHoController {

    private final CanHoService service;

    @Operation(summary = "Tìm căn hộ theo mã/tòa, lọc trạng thái, chỉ căn trống (conTrong=true)")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping
    public TrangKetQua<CanHoDTO> danhSach(@RequestParam(required = false) String tuKhoa,
                                          @RequestParam(required = false) TrangThaiHieuLuc trangThai,
                                          @RequestParam(defaultValue = "false") boolean conTrong,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "20") int size) {
        return service.timKiem(tuKhoa, trangThai, conTrong, page, size);
    }

    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping("/{id}")
    public CanHoDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Tạo căn hộ với diện tích > 0 và ngày hiệu lực (AC-006A/B)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CanHoDTO tao(@Valid @RequestBody CanHoRequest req) {
        return service.tao(req, BaoMat.idHienTai());
    }

    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}")
    public CanHoDTO capNhat(@PathVariable Long id, @Valid @RequestBody CapNhatCanHoRequest req) {
        return service.capNhat(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Thêm phiên bản diện tích từ ngày hiệu lực, giữ lịch sử (AC-006C)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping("/{id}/dien-tich")
    public CanHoDTO capNhatDienTich(@PathVariable Long id, @Valid @RequestBody DienTichRequest req) {
        return service.capNhatDienTich(id, req, BaoMat.idHienTai());
    }

    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}/ngung-hieu-luc")
    public CanHoDTO ngungHieuLuc(@PathVariable Long id) {
        return service.ngungHieuLuc(id, BaoMat.idHienTai());
    }
}
