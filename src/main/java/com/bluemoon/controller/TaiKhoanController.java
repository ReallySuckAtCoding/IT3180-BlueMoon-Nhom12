package com.bluemoon.controller;

import com.bluemoon.dto.*;
import com.bluemoon.model.TrangThaiTaiKhoan;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.NguoiDungService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Tài khoản (BM-US-001, 003, 004, 005)")
@RestController
@RequestMapping("/api/v1/tai-khoan")
@RequiredArgsConstructor
public class TaiKhoanController {

    private final NguoiDungService service;

    // ---- công khai ----
    @Operation(summary = "Gửi yêu cầu đăng ký; tài khoản ở trạng thái Chờ duyệt (AC-001A/B/E)")
    @PostMapping("/dang-ky")
    @ResponseStatus(HttpStatus.CREATED)
    public TaiKhoanDTO dangKy(@Valid @RequestBody DangKyRequest req) {
        return service.dangKy(req);
    }

    // ---- của chính mình ----
    @Operation(summary = "Xem hồ sơ cá nhân (AC-004A)")
    @GetMapping("/me")
    public TaiKhoanDTO hoSo() {
        return service.hoSo(BaoMat.idHienTai());
    }

    @Operation(summary = "Sửa họ tên, SĐT, email của chính mình (AC-004A/B/C)")
    @PutMapping("/me")
    public TaiKhoanDTO capNhatHoSo(@Valid @RequestBody CapNhatHoSoRequest req) {
        return service.capNhatHoSo(BaoMat.idHienTai(), req);
    }

    @Operation(summary = "Đổi mật khẩu của chính mình; hủy các phiên cũ (AC-003A/B/C)")
    @PutMapping("/me/mat-khau")
    public ThongBao doiMatKhau(@Valid @RequestBody DoiMatKhauRequest req) {
        service.doiMatKhau(BaoMat.idHienTai(), req);
        return new ThongBao("Đã đổi mật khẩu. Vui lòng đăng nhập lại.");
    }

    // ---- quản trị ----
    @Operation(summary = "Danh sách tài khoản, lọc trạng thái (mặc định tất cả)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @GetMapping
    public TrangKetQua<TaiKhoanDTO> danhSach(@RequestParam(required = false) TrangThaiTaiKhoan trangThai,
                                            @RequestParam(required = false) String tuKhoa,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return service.timKiem(trangThai, tuKhoa, page, size);
    }

    @PreAuthorize("hasRole('QUAN_TRI')")
    @GetMapping("/{id}")
    public TaiKhoanDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Duyệt yêu cầu, chọn vai trò và quyền (AC-001C)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @PutMapping("/{id}/duyet")
    public TaiKhoanDTO duyet(@PathVariable Long id, @Valid @RequestBody PhanQuyenRequest req) {
        return service.duyet(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Từ chối yêu cầu, bắt buộc lý do (AC-001F)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @PutMapping("/{id}/tu-choi")
    public TaiKhoanDTO tuChoi(@PathVariable Long id, @Valid @RequestBody TuChoiRequest req) {
        return service.tuChoi(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Đổi vai trò/quyền; hủy phiên tài khoản đích, ghi nhật ký (AC-005A)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @PutMapping("/{id}/vai-tro")
    public TaiKhoanDTO doiVaiTro(@PathVariable Long id, @Valid @RequestBody PhanQuyenRequest req) {
        return service.doiVaiTro(id, req, BaoMat.idHienTai());
    }

    @Operation(summary = "Khóa tài khoản; hủy phiên (QD-04)")
    @PreAuthorize("hasRole('QUAN_TRI')")
    @PutMapping("/{id}/khoa")
    public TaiKhoanDTO khoa(@PathVariable Long id) {
        return service.khoa(id, BaoMat.idHienTai());
    }

    @PreAuthorize("hasRole('QUAN_TRI')")
    @PutMapping("/{id}/mo-khoa")
    public TaiKhoanDTO moKhoa(@PathVariable Long id) {
        return service.moKhoa(id, BaoMat.idHienTai());
    }
}
