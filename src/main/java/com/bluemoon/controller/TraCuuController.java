package com.bluemoon.controller;

import com.bluemoon.service.tracuu.TraCuuKhoanThuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Sprint 4 – Part-02: tra cứu khoản thu và lịch sử (BM-US-017, MH-08). Quyền: KHOAN_THU_XEM (D22). */
@Tag(name = "Tra cứu khoản thu (BM-US-017, MH-08)")
@RestController
@RequestMapping("/api/v1/tra-cuu")
@RequiredArgsConstructor
public class TraCuuController {
    private final TraCuuKhoanThuService service;

    @Operation(summary = "Tra cứu khoản bắt buộc (bảng kê đã phát hành) và đóng góp tự nguyện theo hộ, loại, kỳ, đợt, loại phí "
            + "(AC-017A/B); dòng có soPhieu mở được phiếu cũ qua GET /phieu-thu/{soPhieu} (AC-017C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/khoan-thu")
    public TraCuuKhoanThuService.KetQuaTraCuu khoanThu(@RequestParam(required = false) String tuKhoa,
                                                      @RequestParam(required = false) Long hoDanId,
                                                      @RequestParam(required = false) String loai,
                                                      @RequestParam(required = false) String thang,
                                                      @RequestParam(required = false) Long dotId,
                                                      @RequestParam(required = false) Long loaiPhiId,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        return service.traCuu(new TraCuuKhoanThuService.BoLoc(tuKhoa, hoDanId, loai, thang, dotId, loaiPhiId), page, size);
    }
}
