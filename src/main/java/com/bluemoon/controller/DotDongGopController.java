package com.bluemoon.controller;

import com.bluemoon.dto.DotDongGopDTO;
import com.bluemoon.dto.DotDongGopRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.model.TrangThaiDotDongGop;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.DotDongGopService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Đợt đóng góp tự nguyện (BM-US-012, MH-02)")
@RestController
@RequestMapping("/api/v1/dot-dong-gop")
@RequiredArgsConstructor
public class DotDongGopController {

    private final DotDongGopService service;

    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping
    public TrangKetQua<DotDongGopDTO> danhSach(@RequestParam(required = false) TrangThaiDotDongGop trangThai,
                                               @RequestParam(required = false) String tuKhoa,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return service.danhSach(trangThai, tuKhoa, page, size);
    }

    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/{id}")
    public DotDongGopDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Tạo đợt; mã DOT-yyyy-nn tự sinh (AC-012A)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DotDongGopDTO tao(@Valid @RequestBody DotDongGopRequest req) {
        return service.tao(req, BaoMat.idHienTai());
    }

    @Operation(summary = "Kết thúc đợt, ngừng nhận giao dịch mới (AC-012C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @PutMapping("/{id}/ket-thuc")
    public DotDongGopDTO ketThuc(@PathVariable Long id) {
        return service.ketThuc(id, BaoMat.idHienTai());
    }

    @Operation(summary = "Xóa đợt chưa có giao dịch; đã có giao dịch trả 409 DOT_DA_CO_GIAO_DICH (AC-012C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void xoa(@PathVariable Long id) {
        service.xoa(id, BaoMat.idHienTai());
    }
}
