package com.bluemoon.dto;

import com.bluemoon.model.TrangThaiHieuLuc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CanHoDTO(
        Long id,
        String maCanHo,
        String toaNha,
        Integer tang,
        TrangThaiHieuLuc trangThai,
        String ghiChu,
        BigDecimal dienTichHienTai,
        LocalDate dienTichTuNgay,
        String maHoHienHanh,
        Long hoHienHanhId,
        List<LichSuDienTichDTO> lichSuDienTich) {

    public record LichSuDienTichDTO(Long id, BigDecimal dienTich, LocalDate tuNgay, LocalDate denNgay) {
    }
}
