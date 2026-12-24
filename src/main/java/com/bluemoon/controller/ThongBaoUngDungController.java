package com.bluemoon.controller;

import com.bluemoon.dto.ThongBao;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.thongbao.ThongBaoUngDungService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/** Sprint 5 – Thông báo trong ứng dụng (quá hạn phí, đợt đóng góp mới). Ai cũng gọi được; mỗi người chỉ thấy thông báo theo quyền. */
@Tag(name = "Thông báo trong ứng dụng (Sprint 5)")
@RestController
@RequestMapping("/api/v1/thong-bao-ung-dung")
@RequiredArgsConstructor
public class ThongBaoUngDungController {
    private final ThongBaoUngDungService service;

    @Operation(summary = "Danh sách thông báo của tôi (mới nhất trước) + số chưa đọc; chiChuaDoc=true chỉ lấy chưa đọc")
    @GetMapping
    public ThongBaoUngDungService.DanhSachThongBao danhSach(@RequestParam(required = false) String loai,
                                                          @RequestParam(defaultValue = "false") boolean chiChuaDoc,
                                                          @RequestParam(defaultValue = "0") int page,
                                                          @RequestParam(defaultValue = "20") int size) {
        return service.danhSach(BaoMat.hienTai(), loai, chiChuaDoc, page, size);
    }

    @Operation(summary = "Đánh dấu một thông báo đã đọc")
    @PostMapping("/{id}/da-doc")
    public ThongBao daDoc(@PathVariable Long id) {
        service.danhDauDaDoc(BaoMat.hienTai(), id);
        return new ThongBao("Đã đánh dấu đã đọc.");
    }

    @Operation(summary = "Đánh dấu tất cả đã đọc")
    @PostMapping("/da-doc-tat-ca")
    public ThongBao daDocTatCa() {
        int n = service.danhDauTatCa(BaoMat.hienTai());
        return new ThongBao("Đã đánh dấu " + n + " thông báo là đã đọc.");
    }
}
