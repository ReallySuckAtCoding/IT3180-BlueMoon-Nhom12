package com.bluemoon.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * GUI-00 Trang chủ. Sprint 1: số hộ/căn/căn trống, tài khoản chờ duyệt.
 * Sprint 5: taiChinh (chỉ khi có KHOAN_THU_XEM): đã thu, còn thiếu của kỳ hiện tại, số hộ quá hạn, đợt đóng góp đang mở.
 */
public record TongQuanDTO(Long soHoHieuLuc, Long soCanHoHieuLuc, Long soCanHoTrong, Long soTaiKhoanChoDuyet, TaiChinh taiChinh) {

    public TongQuanDTO(Long soHoHieuLuc, Long soCanHoHieuLuc, Long soCanHoTrong, Long soTaiKhoanChoDuyet) {
        this(soHoHieuLuc, soCanHoHieuLuc, soCanHoTrong, soTaiKhoanChoDuyet, null);
    }

    /**
     * @param kyHienTai   kỳ dùng để tính (yyyy-MM): tháng hiện tại nếu đã phát hành, ngược lại kỳ đã phát hành gần nhất; null nếu chưa có
     * @param laThangHienTai false khi kỳ hiển thị không phải tháng hiện tại (tháng này chưa phát hành)
     */
    public record TaiChinh(String kyHienTai, boolean laThangHienTai, BigDecimal phaiThu, BigDecimal daThu, BigDecimal conThieu,
                           BigDecimal tyLeDaThu, int soHoQuaHan, BigDecimal tienQuaHan, List<DotDangMo> dotDangMo, String ghiChu) {
    }

    public record DotDangMo(Long id, String maDot, String ten, LocalDate denNgay, BigDecimal tongDaNhan, BigDecimal mucTieu,
                            BigDecimal phanTramMucTieu, long soHoThamGia) {
    }
}
