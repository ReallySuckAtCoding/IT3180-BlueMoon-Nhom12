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

    // ======================== Sprint 5 – MH-10 mở rộng (Phần 04) ========================
    private final com.bluemoon.service.thongke.ThongKeDongGopService thongKeDongGopService;

    @io.swagger.v3.oas.annotations.Operation(summary = "MH-10 (Sprint 5): mục tiêu, thực nhận, % hoàn thành, theo ngày/so sánh đợt, "
            + "hộ chưa đóng góp (không phải nợ); lọc khoảng ngày, tòa, tầng")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/dong-gop/mh10")
    public com.bluemoon.service.thongke.ThongKeDongGopService.KetQua dongGopMh10(
            @RequestParam(required = false) Long dotId,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate tuNgay,
            @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE) java.time.LocalDate denNgay,
            @RequestParam(required = false) String toaNha,
            @RequestParam(required = false) Integer tang) {
        return thongKeDongGopService.thongKe(new com.bluemoon.service.thongke.ThongKeDongGopService.BoLoc(dotId, tuNgay, denNgay, toaNha, tang));
    }

    @io.swagger.v3.oas.annotations.Operation(summary = "MH-10 (Sprint 5): chi tiết giao dịch đóng góp của một hộ (kèm số phiếu để in lại biên nhận)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/dong-gop/ho/{hoDanId}")
    public com.bluemoon.service.thongke.ThongKeDongGopService.ChiTietHo dongGopCuaHo(@org.springframework.web.bind.annotation.PathVariable Long hoDanId,
                                                                                  @RequestParam(required = false) Long dotId) {
        return thongKeDongGopService.chiTietHo(hoDanId, dotId);
    }
}
