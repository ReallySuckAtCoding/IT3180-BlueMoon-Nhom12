package com.bluemoon;

import com.bluemoon.model.DienTichCanHo;
import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.YearMonth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-013 Lập khoản phải thu theo tháng – AC-013A…D (S3-09, S3-11). */
class US013LapKhoanPhaiThuTest extends KiemThuThuPhiCoSo {

    @org.springframework.beans.factory.annotation.Autowired
    private com.bluemoon.repository.DongPhaiThuRepository phanTu;

    @Test
    @DisplayName("AC-013A: hộ 80 m², giá 5.000 và 7.000 đ/m² → hai dòng 400.000 và 560.000, dự thảo 960.000")
    void ac013a_taoKy() throws Exception {
        haiLoaiPhiMau();
        hoDienTich("HD801", "A-801", "80.00");
        String t = dangNhap("phi01");
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), t, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThaiKy").value("DU_THAO"))
                .andExpect(jsonPath("$.soDuThao").value(1))
                .andExpect(jsonPath("$.tongDuThao").value(960000))
                .andExpect(jsonPath("$.bangKe[0].maHo").value("HD801"))
                .andExpect(jsonPath("$.bangKe[0].trangThai").value("DU_THAO"))
                .andExpect(jsonPath("$.bangKe[0].dong[0].soTien").value(400000))
                .andExpect(jsonPath("$.bangKe[0].dong[1].soTien").value(560000))
                .andExpect(jsonPath("$.bangKe[0].tongTien").value(960000))
                .andExpect(jsonPath("$.thongBao").value("Đã lập xong bảng kê dự thảo cho kỳ " + YearMonth.now().format(java.time.format.DateTimeFormatter.ofPattern("MM/yyyy")) + "."));
        // Người chỉ xem đọc được, không lập được; người không có quyền khoản thu không đọc được
        goi(GET("/api/v1/ky-thu/" + thang), dangNhap("xemphi01"), null).andExpect(status().isOk()).andExpect(jsonPath("$.soDuThao").value(1));
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), dangNhap("xemphi01"), null).andExpect(status().isForbidden());
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), dangNhap("thu01"), null).andExpect(status().isForbidden());
        goi(GET("/api/v1/ky-thu/" + thang), dangNhap("bqt01"), null).andExpect(status().isForbidden());
        goi(POST("/api/v1/ky-thu/2026-13/du-thao"), t, null).andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.thang").exists());
        goi(POST("/api/v1/ky-thu/" + YearMonth.now().plusMonths(2) + "/du-thao"), t, null).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("AC-013B: hộ thiếu diện tích hoặc thiếu đơn giá → liệt kê lỗi theo hộ, không lưu số 0, hộ lỗi không có bảng kê")
    void ac013b_duLieuThieu() throws Exception {
        haiLoaiPhiMau();
        hoDienTich("HD802", "A-802", "80.00");
        HoDan thieu = hoThieuDienTich("HD803", "C-803");
        String t = dangNhap("phi01");
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), t, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soDuThao").value(1))
                .andExpect(jsonPath("$.hoLoi.length()").value(1))
                .andExpect(jsonPath("$.hoLoi[0].maHo").value("HD803"))
                .andExpect(jsonPath("$.hoLoi[0].lyDo[0]").value(org.hamcrest.Matchers.startsWith("Thiếu diện tích tính phí của căn C-803")))
                .andExpect(jsonPath("$.thongBao").value(org.hamcrest.Matchers.containsString("Phát hiện 1 hộ thiếu dữ liệu diện tích hoặc đơn giá")));
        assertThat(bangKeRepo.findByHoDanIdAndKy(thieu.getId(), YearMonth.now().atDay(1))).isEmpty();
        assertThat(bangKeRepo.findAll()).allSatisfy(b -> assertThat(b.getTongTien()).isPositive());

        // Thiếu đơn giá một loại phí → mọi hộ vào danh sách lỗi, không có bảng kê nào
        loaiPhi("PHI_MOI", "Phí chưa có giá", null);
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), t, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soDuThao").value(0))
                .andExpect(jsonPath("$.hoLoi.length()").value(2))
                .andExpect(jsonPath("$.hoLoi[*].lyDo[*]").value(hasItem(org.hamcrest.Matchers.startsWith("Chưa có đơn giá Phí chưa có giá"))));
        assertThat(bangKeRepo.count()).isZero();
    }

    @Test
    @DisplayName("AC-013C: cùng hộ, loại phí, kỳ đã phát hành → chạy lại không sinh khoản trùng, số tiền và giá giữ nguyên")
    void ac013c_chayLai() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD804", "A-804", "80.00");
        duThao();
        phatHanh();
        long soDong = phanTu.count();
        // Đổi diện tích từ ngày 1 của kỳ (dữ liệu sửa sau khi phát hành) rồi chạy lại
        DienTichCanHo cu = dienTichRepo.findFirstByCanHoIdAndDenNgayIsNull(h.getCanHo().getId()).orElseThrow();
        cu.setDenNgay(YearMonth.now().atDay(1));
        dienTichRepo.save(cu);
        DienTichCanHo moi = new DienTichCanHo();
        moi.setCanHo(h.getCanHo());
        moi.setDienTich(new BigDecimal("100.00"));
        moi.setTuNgay(YearMonth.now().atDay(1));
        dienTichRepo.save(moi);
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), dangNhap("phi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soDuThao").value(0))
                .andExpect(jsonPath("$.soDaPhatHanh").value(1))
                .andExpect(jsonPath("$.bangKe[0].tongTien").value(960000))
                .andExpect(jsonPath("$.bangKe[0].dienTich").value(80.0))
                .andExpect(jsonPath("$.bangKe[0].dong[0].donGia").value(5000.0));
        assertThat(bangKeRepo.count()).isEqualTo(1);
        assertThat(phanTu.count()).isEqualTo(soDong);
        // Hộ còn ở dự thảo thì được tính lại theo dữ liệu mới
        hoDienTich("HD805", "A-805", "80.00");
        duThao();
        assertThat(bangKeRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-013D: 80,25 m² × 5.001 đ = 401.330,25 → làm tròn từng dòng về 401.330 đ (HALF_UP)")
    void ac013d_lamTron() throws Exception {
        loaiPhi("PHI_DICH_VU", "Phí dịch vụ chung cư", "5001.00");
        hoDienTich("HD806", "A-806", "80.25");
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), dangNhap("phi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bangKe[0].dong[0].soTienChuaLamTron").value(401330.25))
                .andExpect(jsonPath("$.bangKe[0].dong[0].soTien").value(401330))
                .andExpect(jsonPath("$.bangKe[0].tongTien").value(401330));
        assertThat(phanTu.findAll().get(0).getSoTien()).isEqualByComparingTo("401330");
    }
}
