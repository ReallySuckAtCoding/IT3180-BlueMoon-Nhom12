package com.bluemoon.controller;

import com.bluemoon.dto.BangKeDTO;
import com.bluemoon.dto.KyThuDTO;
import com.bluemoon.dto.PhatHanhDTO;
import com.bluemoon.dto.PhatHanhRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.KyThuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "Kỳ thu, bảng kê và thông báo phí (BM-US-013, BM-US-014, MH-03/04)")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class KyThuController {
    private final KyThuService service;

    @Operation(summary = "Các kỳ đã có bảng kê, kèm số dự thảo / đã phát hành / đã nộp")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/ky-thu")
    public List<Map<String, Object>> danhSach() {
        return service.danhSachKy();
    }

    @Operation(summary = "Chi tiết kỳ yyyy-MM: bảng kê (Tab hộ hợp lệ) và hộ lỗi dữ liệu (Tab lỗi, AC-013B)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/ky-thu/{thang}")
    public KyThuDTO chiTiet(@PathVariable String thang) {
        return service.chiTiet(thang);
    }

    @Operation(summary = "Tạo/tính lại bảng kê dự thảo; bảng kê đã phát hành giữ nguyên (AC-013A…D)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @PostMapping("/ky-thu/{thang}/du-thao")
    public KyThuDTO taoDuThao(@PathVariable String thang) {
        return service.taoDuThao(thang, BaoMat.idHienTai());
    }

    @Operation(summary = "Phát hành dự thảo hợp lệ với hạn nộp bắt buộc; không có dự thảo hợp lệ → 409 (AC-014A, AC-014B)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @PostMapping("/ky-thu/{thang}/phat-hanh")
    public PhatHanhDTO phatHanh(@PathVariable String thang, @Valid @RequestBody PhatHanhRequest req) {
        return service.phatHanh(thang, req.hanNop(), BaoMat.idHienTai());
    }

    @Operation(summary = "Bảng kê đã phát hành/đã nộp (MH-05), lọc theo kỳ, trạng thái DA_PHAT_HANH/DA_NOP, từ khóa")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/bang-ke")
    public TrangKetQua<BangKeDTO> timBangKe(@RequestParam(required = false) String thang,
                                            @RequestParam(required = false) String trangThai,
                                            @RequestParam(required = false) String tuKhoa,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return service.timBangKe(thang, trangThai, tuKhoa, page, size);
    }

    @Operation(summary = "Xem/in lại thông báo phí một hộ: cùng mã, cùng số tiền, không tạo khoản mới (AC-014C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/bang-ke/{id}")
    public BangKeDTO bangKe(@PathVariable Long id) {
        return service.bangKe(id);
    }
}
