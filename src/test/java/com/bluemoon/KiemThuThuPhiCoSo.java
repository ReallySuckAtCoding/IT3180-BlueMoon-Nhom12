package com.bluemoon;

import com.bluemoon.model.BieuPhi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.HoDan;
import com.bluemoon.model.LoaiPhi;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Dữ liệu nền cho ca kiểm thử Sprint 3: 2 loại phí theo m² (5.000 và 7.000 đ/m²/tháng như AC-013A), kỳ = tháng hiện tại. */
abstract class KiemThuThuPhiCoSo extends KiemThuCoSo {

    protected final String thang = YearMonth.now().toString();

    protected LoaiPhi loaiPhi(String ma, String ten, String donGia) {
        LoaiPhi l = new LoaiPhi();
        l.setMa(ma);
        l.setTen(ten);
        l.setCachTinh(CachTinhPhi.THEO_M2);
        l = loaiPhiRepo.save(l);
        if (donGia != null) {
            BieuPhi b = new BieuPhi();
            b.setLoaiPhi(l);
            b.setDonGia(new BigDecimal(donGia));
            b.setTuNgay(LocalDate.of(2026, 1, 1));
            bieuPhiRepo.save(b);
        }
        return l;
    }

    protected void haiLoaiPhiMau() {
        loaiPhi("PHI_DICH_VU", "Phí dịch vụ chung cư", "5000.00");
        loaiPhi("PHI_QUAN_LY", "Phí quản lý vận hành", "7000.00");
    }

    protected HoDan hoDienTich(String maHo, String maCan, String dienTich) {
        HoDan h = new HoDan();
        h.setMaHo(maHo);
        h.setTenChuHo("Chủ hộ " + maHo);
        h.setCanHo(taoCanHo(maCan, dienTich));
        h.setNgayBatDau(LocalDate.of(2026, 1, 1));
        return hoDanRepo.save(h);
    }

    /** Hộ ở căn chưa có diện tích tính phí (dữ liệu thiếu cho AC-013B). */
    protected HoDan hoThieuDienTich(String maHo, String maCan) {
        com.bluemoon.model.CanHo c = new com.bluemoon.model.CanHo();
        c.setMaCanHo(maCan);
        c.setToaNha("Tòa C");
        c.setTang(1);
        c = canHoRepo.save(c);
        HoDan h = new HoDan();
        h.setMaHo(maHo);
        h.setTenChuHo("Chủ hộ " + maHo);
        h.setCanHo(c);
        h.setNgayBatDau(LocalDate.of(2026, 1, 1));
        return hoDanRepo.save(h);
    }

    protected void duThao() throws Exception {
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), dangNhap("phi01"), null).andExpect(status().isOk());
    }

    protected void phatHanh() throws Exception {
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), dangNhap("phi01"), Map.of("hanNop", LocalDate.now().plusDays(10).toString()))
                .andExpect(status().isOk());
    }

    protected long bangKeCua(HoDan h) {
        return bangKeRepo.findByHoDanIdAndKy(h.getId(), YearMonth.now().atDay(1)).orElseThrow().getId();
    }

    protected static String ma() {
        return UUID.randomUUID().toString();
    }

    protected static Map<String, Object> thu(long bangKeId, Object soTien, String maThaoTac) {
        return Map.of("bangKeId", bangKeId, "soTien", soTien, "hinhThuc", "TIEN_MAT", "nguoiNop", "Người nộp thử", "maThaoTac", maThaoTac);
    }
}
