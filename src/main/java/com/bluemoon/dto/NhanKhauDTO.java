package com.bluemoon.dto;

import com.bluemoon.model.GioiTinh;
import com.bluemoon.model.QuanHeChuHo;

import java.time.LocalDate;
import java.util.List;

/** Nhân khẩu kèm nơi cư trú hiện tại; chi tiết có lịch sử cư trú, biến động, tạm trú/vắng, nhật ký. */
public record NhanKhauDTO(Long id, String maNhanKhau, String hoTen, LocalDate ngaySinh, GioiTinh gioiTinh,
                          String soDinhDanh, String ngheNghiep, String ghiChu, LocalDate ngayGhiNhan,
                          Long hoDanId, String maHo, String maCanHo, QuanHeChuHo quanHe, LocalDate cuTruTuNgay,
                          String trangThaiCuTru, String tamTruTamVangHienTai,
                          List<CuTruDTO> lichSuCuTru, List<BienDongDTO> bienDong, List<TamTruTamVangDTO> tamTruTamVang,
                          List<HoDanDTO.NhatKyDTO> nhatKy) {

    public record CuTruDTO(Long id, Long hoDanId, String maHo, String maCanHo, QuanHeChuHo quanHe,
                           LocalDate tuNgay, LocalDate denNgay) {
    }

    public record ThanhVienHoDTO(Long nhanKhauId, String maNhanKhau, String hoTen, LocalDate ngaySinh,
                                 GioiTinh gioiTinh, QuanHeChuHo quanHe, LocalDate tuNgay, LocalDate denNgay) {
    }

    public record DanhSachHoTaiNgayDTO(Long hoDanId, String maHo, String maCanHo, LocalDate ngay,
                                       List<ThanhVienHoDTO> thanhVien) {
    }
}
