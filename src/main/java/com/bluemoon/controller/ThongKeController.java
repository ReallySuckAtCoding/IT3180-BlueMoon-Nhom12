package com.bluemoon.controller;

import com.bluemoon.service.thongke.ThongKeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Sprint 4 – Part-03: thống kê phí bắt buộc (BM-US-018, MH-09) và đóng góp tự nguyện (BM-US-019, MH-10). Quyền xem: KHOAN_THU_XEM (D22). */
@Tag(name = "Thống kê thu phí (BM-US-018, BM-US-019, MH-09/10)")
@RestController
@RequestMapping("/api/v1/thong-ke")
@RequiredArgsConstructor
public class ThongKeController {
    private final ThongKeService service;

    @Operation(summary = "Thống kê kỳ yyyy-MM tại thời điểm chốt T (ngayChot = hết ngày; bỏ trống = hiện tại): "
            + "phải thu, đã thu, còn thiếu, tỷ lệ theo tiền, hộ quá hạn (AC-018A…C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/phi-bat-buoc")
    public ThongKeService.ThongKePhi phiBatBuoc(@RequestParam(required = false) String thang,
                                                @RequestParam(required = false) String ngayChot) {
        return service.thongKePhi(thang, ngayChot);
    }

    @Operation(summary = "Thống kê đóng góp tự nguyện theo đợt (bỏ trống dotId = mọi đợt): tổng thực nhận, số hộ khác nhau, "
            + "danh sách hộ tham gia; không có nợ/phạt (AC-019A…C)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/dong-gop")
    public ThongKeService.ThongKeDongGop dongGop(@RequestParam(required = false) Long dotId,
                                                @RequestParam(required = false) String ngayChot) {
        return service.thongKeDongGop(dotId, ngayChot);
    }
}
