package com.bluemoon.controller;

import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.service.kiemtoan.KiemToanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/** Sprint 5 – Audit log: CHỈ ĐỌC, chỉ Quản trị. Không có API sửa/xóa (PUT/DELETE → 405). */
@Tag(name = "Nhật ký kiểm toán (Sprint 5)")
@RestController
@RequestMapping("/api/v1/nhat-ky-kiem-toan")
@RequiredArgsConstructor
public class KiemToanController {
    private final KiemToanService service;

    @Operation(summary = "Tra cứu nhật ký kiểm toán: ai, lúc nào, thao tác gì, đối tượng nào, kết quả (chỉ Quản trị)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @GetMapping
    public TrangKetQua<KiemToanService.NhatKyDTO> danhSach(@RequestParam(required = false) String loai,
                                                           @RequestParam(required = false) String doiTuong,
                                                           @RequestParam(required = false) String ketQua,
                                                           @RequestParam(required = false) String tenDangNhap,
                                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
                                                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay,
                                                           @RequestParam(defaultValue = "0") int page,
                                                           @RequestParam(defaultValue = "20") int size) {
        return service.timKiem(loai, doiTuong, ketQua, tenDangNhap, tuNgay, denNgay, page, size);
    }
}
