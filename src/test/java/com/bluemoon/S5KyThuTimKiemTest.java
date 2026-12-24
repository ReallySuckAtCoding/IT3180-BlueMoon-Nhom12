package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiHieuLuc;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 5 – Phần 03 (chống trùng kỳ thu, dữ liệu nghiệp vụ): LG-22, LG-16, LG-25. */
class S5KyThuTimKiemTest extends KiemThuThuPhiCoSo {

    /** Dữ liệu cũ bị LG-10 (trước Sprint 5): ghi thẳng hộ thứ hai vào cùng căn, cùng thời gian. */
    private HoDan hoChongLanCu(HoDan cu, String maHo) {
        cu.setTrangThai(TrangThaiHieuLuc.NGUNG);
        cu.setNgayNgung(LocalDate.now().plusYears(1));
        cu.setLyDoNgung("Dữ liệu cũ");
        hoDanRepo.save(cu);
        HoDan moi = new HoDan();
        moi.setMaHo(maHo);
        moi.setTenChuHo("Chủ hộ " + maHo);
        moi.setCanHo(cu.getCanHo());
        moi.setNgayBatDau(LocalDate.of(2026, 1, 1));
        return hoDanRepo.save(moi);
    }

    @Test
    @DisplayName("LG-22: căn có 2 hộ chồng lấn (dữ liệu cũ) → không sinh 2 bảng kê; cả 2 hộ vào danh sách lỗi; hộ khác vẫn phát hành")
    void lg22_khongHaiBangKeMotCan() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD801", "A-303", "70.00");
        HoDan b = hoChongLanCu(a, "HD802");
        HoDan c = hoDienTich("HD803", "A-304", "50.00");
        String t = dangNhap("phi01");
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.bangKe.length()").value(1))
                .andExpect(jsonPath("$.hoLoi.length()").value(2));
        LocalDate ky = YearMonth.now().atDay(1);
        assertThat(bangKeRepo.findByHoDanIdAndKy(a.getId(), ky)).isEmpty();
        assertThat(bangKeRepo.findByHoDanIdAndKy(b.getId(), ky)).isEmpty();
        assertThat(bangKeRepo.findByHoDanIdAndKy(c.getId(), ky)).isPresent();
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of("hanNop", LocalDate.now().plusDays(10).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhatHanh").value(1))
                .andExpect(jsonPath("$.hoBiChan.length()").value(2));
        // Lập lại kỳ: vẫn một bảng kê cho mỗi căn
        goi(POST("/api/v1/ky-thu/" + thang + "/du-thao"), t, null).andExpect(status().isOk());
        assertThat(bangKeRepo.theoKy(ky)).hasSize(1);
    }

    @Test
    @DisplayName("LG-22: bảng kê lưu căn hộ; CSDL chặn bảng kê thứ hai cùng căn cùng kỳ (UNIQUE can_ho_id, ky)")
    void lg22_rangBuocCsdl() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD811", "B-101", "60.00");
        duThao();
        var bk = bangKeRepo.findByHoDanIdAndKy(a.getId(), YearMonth.now().atDay(1)).orElseThrow();
        assertThat(bk.getCanHo().getId()).isEqualTo(a.getCanHo().getId());
        HoDan b = hoChongLanCu(a, "HD812");
        com.bluemoon.model.BangKeThu thu2 = new com.bluemoon.model.BangKeThu();
        thu2.setHoDan(b);
        thu2.setCanHo(b.getCanHo());
        thu2.setKy(YearMonth.now().atDay(1));
        thu2.setTongTien(java.math.BigDecimal.ONE);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> bangKeRepo.saveAndFlush(thu2))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("LG-16: tìm nhân khẩu bằng % hoặc _ chỉ khớp tên chứa đúng ký tự đó, không trả toàn bộ")
    void lg16_timPhanTram() throws Exception {
        HoDan h = taoHo("HD821", "C-821");
        String t = dangNhap("bqt01");
        themNhanKhau(t, h.getId(), "Nguyễn Văn A", null, "CHU_HO", "2026-01-01");
        themNhanKhau(t, h.getId(), "Trần Thị B", null, "CON", "2026-01-01");
        goi(GET("/api/v1/nhan-khau").param("tuKhoa", "%"), t, null).andExpect(status().isOk()).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/nhan-khau").param("tuKhoa", "_"), t, null).andExpect(status().isOk()).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/nhan-khau").param("tuKhoa", "!"), t, null).andExpect(status().isOk()).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/nhan-khau").param("tuKhoa", "Văn"), t, null).andExpect(jsonPath("$.tongSo").value(1));
        // Tên thật có ký tự _ vẫn tìm được
        themNhanKhau(t, h.getId(), "Le_Test", null, "CON", "2026-01-01");
        goi(GET("/api/v1/nhan-khau").param("tuKhoa", "_"), t, null).andExpect(jsonPath("$.tongSo").value(1));
    }

    @Test
    @DisplayName("LG-25: tra cứu khoản thu với từ khóa % hoặc _ → không có kết quả, không trả toàn bộ khoản")
    void lg25_traCuuPhanTram() throws Exception {
        haiLoaiPhiMau();
        hoDienTich("HD831", "D-831", "70.00");
        hoDienTich("HD832", "D-832", "70.00");
        duThao();
        phatHanh();
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/tra-cuu/khoan-thu"), t, null).andExpect(jsonPath("$.tongSo").value(2));
        goi(GET("/api/v1/tra-cuu/khoan-thu").param("tuKhoa", "%"), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(0)).andExpect(jsonPath("$.thongBao").exists());
        goi(GET("/api/v1/tra-cuu/khoan-thu").param("tuKhoa", "_"), t, null).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=HD831"), t, null).andExpect(jsonPath("$.tongSo").value(1));
    }
}
