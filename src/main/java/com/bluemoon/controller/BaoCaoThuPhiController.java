package com.bluemoon.controller;

import com.bluemoon.security.BaoMat;
import com.bluemoon.security.NguoiDungHienTai;
import com.bluemoon.service.baocao.BaoCaoThuPhiService;
import com.bluemoon.service.baocao.PhanHoiFile;
import com.bluemoon.service.tracuu.TraCuuKhoanThuService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Sprint 4 – Part-04: xuất báo cáo thu phí XLSX (BM-US-020). Quyền KHOAN_THU_XEM (D22, Proposed); có nhật ký XUAT_BAO_CAO. */
@Tag(name = "Xuất báo cáo thu phí (BM-US-020)")
@RestController
@RequestMapping("/api/v1/bao-cao/thu-phi")
@RequiredArgsConstructor
public class BaoCaoThuPhiController {
    private final BaoCaoThuPhiService service;

    @Operation(summary = "XLSX thống kê phí bắt buộc kỳ yyyy-MM tại thời điểm chốt (cùng số liệu MH-09)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/phi-bat-buoc/xuat")
    public ResponseEntity<byte[]> phi(@RequestParam(required = false) String thang, @RequestParam(required = false) String ngayChot) {
        NguoiDungHienTai nd = BaoMat.hienTai();
        BaoCaoThuPhiService.FileBaoCao f = service.xuatPhi(thang, ngayChot, nd.id(), nd.tenDangNhap());
        return PhanHoiFile.xlsx(f.tenFile(), f.noiDung());
    }

    @Operation(summary = "XLSX thống kê đóng góp tự nguyện theo đợt (cùng số liệu MH-10)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/dong-gop/xuat")
    public ResponseEntity<byte[]> dongGop(@RequestParam(required = false) Long dotId, @RequestParam(required = false) String ngayChot) {
        NguoiDungHienTai nd = BaoMat.hienTai();
        BaoCaoThuPhiService.FileBaoCao f = service.xuatDongGop(dotId, ngayChot, nd.id(), nd.tenDangNhap());
        return PhanHoiFile.xlsx(f.tenFile(), f.noiDung());
    }

    @Operation(summary = "XLSX kết quả tra cứu khoản thu theo bộ lọc (cùng dữ liệu MH-08, toàn bộ trang)")
    @PreAuthorize("hasAuthority('KHOAN_THU_XEM')")
    @GetMapping("/tra-cuu/xuat")
    public ResponseEntity<byte[]> traCuu(@RequestParam(required = false) String tuKhoa, @RequestParam(required = false) Long hoDanId,
                                         @RequestParam(required = false) String loai, @RequestParam(required = false) String thang,
                                         @RequestParam(required = false) Long dotId, @RequestParam(required = false) Long loaiPhiId) {
        NguoiDungHienTai nd = BaoMat.hienTai();
        BaoCaoThuPhiService.FileBaoCao f = service.xuatTraCuu(new TraCuuKhoanThuService.BoLoc(tuKhoa, hoDanId, loai, thang, dotId, loaiPhiId),
                nd.id(), nd.tenDangNhap());
        return PhanHoiFile.xlsx(f.tenFile(), f.noiDung());
    }
}
