package com.bluemoon.controller;

import com.bluemoon.dto.KetThucRequest;
import com.bluemoon.dto.TamTruTamVangDTO;
import com.bluemoon.dto.TamTruTamVangRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.model.LoaiTamTruTamVang;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.TamTruTamVangService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Tag(name = "Tạm trú / tạm vắng (BM-US-009)")
@RestController
@RequestMapping("/api/v1/tam-tru-tam-vang")
@RequiredArgsConstructor
public class TamTruTamVangController {

    private final TamTruTamVangService service;

    @Operation(summary = "Danh sách/lịch sử; lọc theo loại, nhân khẩu, từ khóa, hiệu lực tại ngày")
    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping
    public TrangKetQua<TamTruTamVangDTO> danhSach(@RequestParam(required = false) LoaiTamTruTamVang loai,
                                                  @RequestParam(required = false) Long nhanKhauId,
                                                  @RequestParam(required = false) String tuKhoa,
                                                  @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hieuLucNgay,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return service.danhSach(loai, nhanKhauId, tuKhoa, hieuLucNgay, page, size);
    }

    @Operation(summary = "Ghi tạm trú/tạm vắng [tuNgay, denNgay] – tính cả ngày cuối (AC-009A/B, LG-21)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TamTruTamVangDTO tao(@Valid @RequestBody TamTruTamVangRequest req) {
        return service.tao(req, BaoMat.idHienTai());
    }

    @Operation(summary = "Kết thúc / đổi ngày kết thúc; không có xóa (AC-009C)")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PutMapping("/{id}/ket-thuc")
    public TamTruTamVangDTO ketThuc(@PathVariable Long id, @Valid @RequestBody KetThucRequest req) {
        return service.ketThuc(id, req, BaoMat.idHienTai());
    }
}
