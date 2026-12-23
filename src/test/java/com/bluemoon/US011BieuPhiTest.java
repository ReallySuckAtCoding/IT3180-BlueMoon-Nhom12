package com.bluemoon;

import com.bluemoon.model.BieuPhi;
import com.bluemoon.model.CachTinhPhi;
import com.bluemoon.model.LoaiPhi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-011 Biểu phí bắt buộc – AC-011A…C (S2-16, S2-18). Ngày tính tương đối theo tháng hiện tại. */
class US011BieuPhiTest extends KiemThuCoSo {

    LoaiPhi dichVu;
    BieuPhi giaCu;
    final LocalDate thangNay = LocalDate.now().withDayOfMonth(1);
    final LocalDate thangSau = thangNay.plusMonths(1);

    @BeforeEach
    void duLieuPhi() {
        dichVu = new LoaiPhi();
        dichVu.setMa("PHI_DICH_VU");
        dichVu.setTen("Phí dịch vụ chung cư");
        dichVu.setCachTinh(CachTinhPhi.THEO_M2);
        dichVu = loaiPhiRepo.save(dichVu);
        LoaiPhi quanLy = new LoaiPhi();
        quanLy.setMa("PHI_QUAN_LY");
        quanLy.setTen("Phí quản lý vận hành");
        quanLy.setCachTinh(CachTinhPhi.THEO_M2);
        loaiPhiRepo.save(quanLy);
        giaCu = new BieuPhi();
        giaCu.setLoaiPhi(dichVu);
        giaCu.setDonGia(new BigDecimal("5000.00"));
        giaCu.setTuNgay(LocalDate.of(2026, 1, 1));
        giaCu = bieuPhiRepo.save(giaCu);
    }

    @Test
    @DisplayName("AC-011A: loại phí hợp lệ + đơn giá + ngày áp dụng → lưu phiên bản dùng cho kỳ tương ứng")
    void ac011a_luuPhienBan() throws Exception {
        String t = dangNhap("phi01");
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6000", thangSau, null)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.donGia").value(6000.00))
                .andExpect(jsonPath("$.trangThai").value("SAP_AP_DUNG"));
        goi(GET("/api/v1/loai-phi?ngay=" + thangSau), t, null)
                .andExpect(jsonPath("$[0].donGiaApDung").value(6000.00));
        goi(GET("/api/v1/bieu-phi/xem-truoc?loaiPhiId=" + dichVu.getId() + "&dienTich=80.55&ngay=" + thangSau), t, null)
                .andExpect(jsonPath("$.soTien").value(483300)); // 80.55 × 6000 = 483.300
        // Tài khoản chỉ xem phí được xem nhưng không được thêm
        String xem = dangNhap("xemphi01");
        goi(GET("/api/v1/bieu-phi"), xem, null).andExpect(status().isOk());
        goi(POST("/api/v1/bieu-phi"), xem, bp(dichVu.getId(), "7000", thangSau.plusMonths(1), null)).andExpect(status().isForbidden());
        assertThat(bieuPhiRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-011B: thiếu đơn giá, số âm/0, ngày sai hoặc giai đoạn chồng → báo lỗi, không lưu")
    void ac011b_baoLoi() throws Exception {
        String t = dangNhap("phi01");
        Map<String, Object> thieu = bp(dichVu.getId(), null, thangSau, null);
        goi(POST("/api/v1/bieu-phi"), t, thieu).andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.donGia").exists());
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "-100", thangSau, null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.donGia").value("Đơn giá phải là số lớn hơn 0."));
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "0", thangSau, null)).andExpect(status().isBadRequest());
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6000", thangSau.plusDays(4), null)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.tuNgay").exists());
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6000", thangSau, thangSau)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.denNgay").exists());
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6000", thangNay.minusMonths(1), null)).andExpect(status().isBadRequest());
        // Giai đoạn chồng: phiên bản có thời hạn [T+2, T+5) rồi thêm [T+3, …)
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6000", thangNay.plusMonths(2), thangNay.plusMonths(5))).andExpect(status().isCreated());
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6500", thangNay.plusMonths(3), null)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("BIEU_PHI_CHONG_GIAI_DOAN"))
                .andExpect(jsonPath("$.loi_truong.tuNgay").exists());
        // Trùng đúng ngày bắt đầu của phiên bản đang mở cũng là chồng
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "6500", LocalDate.of(2026, 1, 1).isBefore(thangNay) ? thangNay.plusMonths(2) : thangNay, null))
                .andExpect(status().isConflict());
        assertThat(bieuPhiRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-011C: đổi giá cho kỳ sau → phiên bản mới; giá kỳ cũ giữ nguyên, không có API sửa giá")
    void ac011c_kyCuKhongDoi() throws Exception {
        String t = dangNhap("phi01");
        goi(POST("/api/v1/bieu-phi"), t, bp(dichVu.getId(), "5500", thangSau, null)).andExpect(status().isCreated());
        BieuPhi cu = bieuPhiRepo.findById(giaCu.getId()).orElseThrow();
        assertThat(cu.getDonGia()).isEqualByComparingTo("5000");
        assertThat(cu.getTuNgay()).isEqualTo(LocalDate.of(2026, 1, 1));
        assertThat(cu.getDenNgay()).isEqualTo(thangSau);
        goi(GET("/api/v1/bieu-phi/xem-truoc?loaiPhiId=" + dichVu.getId() + "&dienTich=80&ngay=" + thangNay), t, null)
                .andExpect(jsonPath("$.donGia").value(5000.00)).andExpect(jsonPath("$.soTien").value(400000));
        goi(GET("/api/v1/bieu-phi/xem-truoc?loaiPhiId=" + dichVu.getId() + "&dienTich=80&ngay=" + thangSau), t, null)
                .andExpect(jsonPath("$.donGia").value(5500.00)).andExpect(jsonPath("$.soTien").value(440000));
        goi(PUT("/api/v1/bieu-phi/" + giaCu.getId()), t, Map.of("donGia", 1)).andExpect(status().isMethodNotAllowed());
        goi(DELETE("/api/v1/bieu-phi/" + giaCu.getId()), t, null).andExpect(status().isMethodNotAllowed());
        goi(GET("/api/v1/bieu-phi?loaiPhiId=" + dichVu.getId()), t, null)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].trangThai").value("DANG_AP_DUNG"));
        assertThat(nhatKyRepo.findAll()).anyMatch(n -> n.getHanhDong().equals("THEM_BIEU_PHI") && n.getNoiDung().contains("kết thúc tại " + com.bluemoon.service.DinhDang.ngay(thangSau)));
    }

    private static Map<String, Object> bp(long loai, String donGia, LocalDate tu, LocalDate den) {
        Map<String, Object> m = new HashMap<>();
        m.put("loaiPhiId", loai);
        if (donGia != null) m.put("donGia", new BigDecimal(donGia));
        m.put("tuNgay", tu.toString());
        if (den != null) m.put("denNgay", den.toString());
        return m;
    }
}
