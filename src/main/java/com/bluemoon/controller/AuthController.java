package com.bluemoon.controller;

import com.bluemoon.dto.DangNhapRequest;
import com.bluemoon.dto.DangNhapResponse;
import com.bluemoon.dto.ThongBao;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Xác thực (BM-US-002)")
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Đăng nhập, nhận JWT (AC-002A/B, AC-001D)")
    @PostMapping("/dang-nhap")
    public DangNhapResponse dangNhap(@Valid @RequestBody DangNhapRequest req) {
        return authService.dangNhap(req);
    }

    @Operation(summary = "Đăng xuất: hủy mọi phiên của tài khoản (AC-002C)")
    @PostMapping("/dang-xuat")
    public ThongBao dangXuat() {
        authService.dangXuat(BaoMat.idHienTai());
        return new ThongBao("Đã đăng xuất.");
    }
}
