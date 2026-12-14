package com.bluemoon.controller;

import com.bluemoon.dto.BienDongDTO;
import com.bluemoon.dto.BienDongRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.BienDongService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Biến động nhân khẩu (BM-US-008)")
@RestController
@RequestMapping("/api/v1/bien-dong")
@RequiredArgsConstructor
public class BienDongController {

    private final BienDongService service;

    @PreAuthorize("hasAuthority('HO_DAN_XEM')")
    @GetMapping
    public TrangKetQua<BienDongDTO> danhSach(@RequestParam(required = false) Long nhanKhauId,
                                             @RequestParam(required = false) Long hoDanId,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "20") int size) {
        return service.danhSach(nhanKhauId, hoDanId, page, size);
    }

    @Operation(summary = "Ghi chuyển đến / chuyển đi / đổi quan hệ từ ngày D; mâu thuẫn trả 409 KHOANG_CU_TRU_XUNG_DOT hoặc QUAN_HE_XUNG_DOT")
    @PreAuthorize("hasAuthority('HO_DAN_SUA')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BienDongDTO ghi(@Valid @RequestBody BienDongRequest req) {
        return service.ghi(req, BaoMat.idHienTai());
    }
}
