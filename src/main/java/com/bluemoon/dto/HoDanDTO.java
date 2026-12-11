package com.bluemoon.dto;

import com.bluemoon.model.TrangThaiHieuLuc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record HoDanDTO(
        Long id,
        String maHo,
        String tenChuHo,
        String soDienThoai,
        Long canHoId,
        String maCanHo,
        String toaNha,
        BigDecimal dienTichHienTai,
        LocalDate dienTichTuNgay,
        LocalDate ngayBatDau,
        TrangThaiHieuLuc trangThai,
        LocalDate ngayNgung,
        String lyDoNgung,
        List<CanHoDTO.LichSuDienTichDTO> lichSuDienTich,
        List<NhatKyDTO> nhatKy) {

    public record NhatKyDTO(String hanhDong, String noiDung, java.time.LocalDateTime thoiGian) {
    }
}
