package com.bluemoon.controller;

import com.bluemoon.dto.BieuPhiDTO;
import com.bluemoon.dto.BieuPhiRequest;
import com.bluemoon.dto.LoaiPhiDTO;
import com.bluemoon.dto.XemTruocPhiDTO;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.BieuPhiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Tag(name = "Loại phí và biểu phí bắt buộc (BM-US-011, MH-01)")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BieuPhiController {

    private final BieuPhiService service;

    @Operation(summary = "Danh sách loại phí bắt buộc kèm đơn giá áp dụng tại ngày")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/loai-phi")
    public List<LoaiPhiDTO> loaiPhi(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return service.danhSachLoaiPhi(ngay);
    }

    @Operation(summary = "Các phiên bản biểu phí (mới nhất trước); trạng thái tính theo ngày xem")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/bieu-phi")
    public List<BieuPhiDTO> danhSach(@RequestParam(required = false) Long loaiPhiId,
                                     @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return service.danhSach(loaiPhiId, ngay);
    }

    @Operation(summary = "Xem trước số tiền một tháng: diện tích × đơn giá, HALF_UP về đồng")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/bieu-phi/xem-truoc")
    public XemTruocPhiDTO xemTruoc(@RequestParam Long loaiPhiId, @RequestParam(required = false) BigDecimal dienTich,
                                   @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngay) {
        return service.xemTruoc(loaiPhiId, dienTich, ngay);
    }

    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/bieu-phi/{id}")
    public BieuPhiDTO chiTiet(@PathVariable Long id) {
        return service.chiTiet(id);
    }

    @Operation(summary = "Thêm phiên bản biểu phí; chồng giai đoạn trả 409 BIEU_PHI_CHONG_GIAI_DOAN. Không có API sửa giá (AC-011C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_CAU_HINH')")
    @PostMapping("/bieu-phi")
    @ResponseStatus(HttpStatus.CREATED)
    public BieuPhiDTO tao(@Valid @RequestBody BieuPhiRequest req) {
        return service.tao(req, BaoMat.idHienTai());
    }
}
