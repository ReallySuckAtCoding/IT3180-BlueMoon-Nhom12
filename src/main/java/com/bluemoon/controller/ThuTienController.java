package com.bluemoon.controller;

import com.bluemoon.dto.DongGopRequest;
import com.bluemoon.dto.HoTheoDotDTO;
import com.bluemoon.dto.PhieuThuDTO;
import com.bluemoon.dto.ThuPhiRequest;
import com.bluemoon.dto.TrangKetQua;
import com.bluemoon.security.BaoMat;
import com.bluemoon.service.DongGopService;
import com.bluemoon.service.PhieuThuService;
import com.bluemoon.service.ThuPhiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Thu phí, đóng góp và phiếu thu (BM-US-015, BM-US-016, MH-05/06/07)")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ThuTienController {
    private final ThuPhiService thuPhiService;
    private final DongGopService dongGopService;
    private final PhieuThuService phieuThuService;
    private final com.bluemoon.service.kiemtoan.KiemToanService kiemToan; // Sprint 5: audit log

    private static com.bluemoon.service.kiemtoan.KiemToanService.DoiTuong phieu(ThuPhiService.KetQua kq, String viec) {
        PhieuThuDTO p = kq.phieu();
        return com.bluemoon.service.kiemtoan.KiemToanService.DoiTuong.cua(p.id(), p.soPhieu(),
                (kq.moiTao() ? viec : "Gửi lặp cùng mã thao tác, trả lại phiếu cũ – " + viec) + ": phiếu " + p.soPhieu()
                        + ", hộ " + p.maHo() + ", " + p.tongTien().toPlainString() + " đ, " + p.tenHinhThuc());
    }

    @Operation(summary = "Thu đủ một bảng kê (QD-10). 201 = ghi mới; 200 = gửi lặp cùng mã thao tác, trả phiếu cũ (AC-015C); "
            + "409 BANG_KE_DA_NOP khi đã nộp; 400 SO_TIEN_KHONG_KHOP khi số tiền khác tổng")
    @PreAuthorize("hasAuthority('THU_TIEN')")
    @PostMapping("/thu-phi")
    public ResponseEntity<PhieuThuDTO> thuPhi(@Valid @RequestBody ThuPhiRequest req) {
        ThuPhiService.KetQua kq = kiemToan.thucHien("GHI_NHAN_THU_PHI", "PHIEU_THU",
                com.bluemoon.service.kiemtoan.KiemToanService.DoiTuong.cua(req.bangKeId(), null, "Ghi nhận thu phí bảng kê #" + req.bangKeId()),
                () -> thuPhiService.thu(req, BaoMat.idHienTai()), k -> phieu(k, "Ghi nhận thu phí bắt buộc"));
        return ResponseEntity.status(kq.moiTao() ? HttpStatus.CREATED : HttpStatus.OK).body(kq.phieu());
    }

    @Operation(summary = "Ghi nhận đóng góp tự nguyện cho đợt Đang mở (AC-016A…D); gửi lặp cùng mã thao tác trả phiếu cũ (200)")
    @PreAuthorize("hasAuthority('THU_TIEN')")
    @PostMapping("/dong-gop")
    public ResponseEntity<PhieuThuDTO> dongGop(@Valid @RequestBody DongGopRequest req) {
        ThuPhiService.KetQua kq = kiemToan.thucHien("GHI_NHAN_DONG_GOP", "PHIEU_THU",
                com.bluemoon.service.kiemtoan.KiemToanService.DoiTuong.cua(req.dotDongGopId(), null,
                        "Ghi nhận đóng góp đợt #" + req.dotDongGopId() + " cho hộ #" + req.hoDanId()),
                () -> dongGopService.ghiNhan(req, BaoMat.idHienTai()), k -> phieu(k, "Ghi nhận đóng góp tự nguyện"));
        return ResponseEntity.status(kq.moiTao() ? HttpStatus.CREATED : HttpStatus.OK).body(kq.phieu());
    }

    @Operation(summary = "Hộ theo đợt: số lần, tổng đã đóng, Đã đóng góp / Chưa ghi nhận (không có số nợ, AC-016B)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/dot-dong-gop/{id}/ho")
    public TrangKetQua<HoTheoDotDTO> hoTheoDot(@PathVariable Long id, @RequestParam(required = false) String tuKhoa,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        return dongGopService.hoTheoDot(id, tuKhoa, page, size);
    }

    @Operation(summary = "Xem/in lại phiếu thu theo số phiếu: giữ nguyên số phiếu và số tiền, không tạo lần thu mới (MH-07)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/phieu-thu/{soPhieu}")
    public PhieuThuDTO phieuThu(@PathVariable String soPhieu) {
        return phieuThuService.chiTiet(soPhieu);
    }
}
