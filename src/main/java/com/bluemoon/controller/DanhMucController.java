package com.bluemoon.controller;

import com.bluemoon.dto.DanhMucPhanQuyenDTO;
import com.bluemoon.dto.DanhMucPhanQuyenDTO.Muc;
import com.bluemoon.dto.TongQuanDTO;
import com.bluemoon.model.*;
import com.bluemoon.repository.CanHoRepository;
import com.bluemoon.repository.HoDanRepository;
import com.bluemoon.repository.NguoiDungRepository;
import com.bluemoon.security.BaoMat;
import com.bluemoon.security.NguoiDungHienTai;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;

@Tag(name = "Danh mục và trang chủ")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class DanhMucController {

    private final HoDanRepository hoDanRepository;
    private final CanHoRepository canHoRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final com.bluemoon.service.trangchu.TrangChuService trangChuService; // Sprint 5

    /** Danh mục vai trò/quyền/trạng thái dùng cho giao diện phân quyền. */
    @GetMapping("/danh-muc/phan-quyen")
    public DanhMucPhanQuyenDTO danhMucPhanQuyen() {
        return new DanhMucPhanQuyenDTO(
                Arrays.stream(VaiTro.values()).map(v -> new Muc(v.name(), v.getTen())).toList(),
                Arrays.stream(Quyen.values()).map(q -> new Muc(q.name(), q.getTen())).toList(),
                Arrays.stream(TrangThaiTaiKhoan.values()).map(t -> new Muc(t.name(), t.getTen())).toList());
    }

    /** GUI-00: số liệu tối thiểu theo quyền người xem. */
    @GetMapping("/trang-chu/tong-quan")
    public TongQuanDTO tongQuan() {
        NguoiDungHienTai nd = BaoMat.hienTai();
        boolean xemHo = nd.quyen().contains(Quyen.HO_DAN_XEM);
        boolean quanTri = nd.vaiTro() == VaiTro.QUAN_TRI;
        Long soCan = xemHo ? canHoRepository.countByTrangThai(TrangThaiHieuLuc.HIEU_LUC) : null;
        Long soHo = xemHo ? hoDanRepository.countByTrangThai(TrangThaiHieuLuc.HIEU_LUC) : null;
        // Sprint 5 (LG-10): căn trống = căn không có hộ nào cư trú hôm nay (hộ ngừng với ngày tương lai vẫn đang ở)
        Long soCanTrong = xemHo ? Math.max(0, soCan - hoDanRepository.demCanCoHoCuTruTai(java.time.LocalDate.now())) : null;
        boolean xemThu = nd.quyen().contains(Quyen.KHOAN_THU_XEM) || quanTri;
        return new TongQuanDTO(soHo, soCan, soCanTrong,
                quanTri ? nguoiDungRepository.countByTrangThai(TrangThaiTaiKhoan.CHO_DUYET) : null,
                xemThu ? trangChuService.taiChinh() : null);
    }
}
