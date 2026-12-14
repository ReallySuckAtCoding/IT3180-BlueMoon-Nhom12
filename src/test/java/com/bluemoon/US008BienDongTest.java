package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-008 Ghi nhận biến động nhân khẩu – AC-008A…C (S2-08, S2-10). */
class US008BienDongTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-008A: chuyển đi từ D → trước D vẫn thuộc hộ A, từ D không còn")
    void ac008a_chuyenDi() throws Exception {
        HoDan a = taoHo("HD201", "C-201");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, a.getId(), "Người Chuyển", null, "CON", "2026-01-01");
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DI", "2026-11-01", null, null))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.maHoCu").value("HD201"));
        goi(GET("/api/v1/ho-dan/" + a.getId() + "/nhan-khau?ngay=2026-10-31"), t, null)
                .andExpect(jsonPath("$.thanhVien.length()").value(1));
        goi(GET("/api/v1/ho-dan/" + a.getId() + "/nhan-khau?ngay=2026-11-01"), t, null)
                .andExpect(jsonPath("$.thanhVien.length()").value(0));
        goi(GET("/api/v1/nhan-khau/" + nk), t, null)
                .andExpect(jsonPath("$.lichSuCuTru[0].denNgay").value("2026-11-01"))
                .andExpect(jsonPath("$.bienDong[0].loai").value("CHUYEN_DI"));
    }

    @Test
    @DisplayName("AC-008B: ngày/quan hệ mâu thuẫn lịch sử → 409 rõ xung đột, không ghi đè")
    void ac008b_xungDot() throws Exception {
        HoDan a = taoHo("HD202", "C-202");
        HoDan b = taoHo("HD203", "C-203");
        String t = dangNhap("bqt01");
        long chuB = themNhanKhau(t, b.getId(), "Chủ Hộ B", null, "CHU_HO", "2026-01-01");
        long nk = themNhanKhau(t, a.getId(), "Người A", null, "CON", "2026-03-01");
        long soBdTruoc = bienDongRepo.count(), soCtTruoc = cuTruRepo.count();

        // Chuyển đi trước/đúng ngày bắt đầu cư trú
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DI", "2026-03-01", null, null)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("KHOANG_CU_TRU_XUNG_DOT"))
                .andExpect(jsonPath("$.loi_truong.ngayHieuLuc").exists());
        // Chuyển đến hộ khác khi chưa chuyển đi khỏi hộ hiện tại
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DEN", "2026-06-01", b.getId(), "CON")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("KHOANG_CU_TRU_XUNG_DOT"));
        // Hai chủ hộ cùng lúc
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DI", "2026-06-01", null, null)).andExpect(status().isCreated());
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DEN", "2026-06-01", b.getId(), "CHU_HO")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("QUAN_HE_XUNG_DOT"));
        // Chuyển đến với ngày trước ngày chuyển đi đã ghi (chồng lịch sử)
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DEN", "2026-05-01", b.getId(), "CON")).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("KHOANG_CU_TRU_XUNG_DOT"));
        assertThat(bienDongRepo.count()).isEqualTo(soBdTruoc + 1);
        assertThat(cuTruRepo.count()).isEqualTo(soCtTruoc);
        // Đổi chủ hộ đúng trình tự thì được: chủ cũ → Khác, rồi người mới → Chủ hộ
        goi(POST("/api/v1/bien-dong"), t, bd(chuB, "DOI_QUAN_HE", "2026-07-01", null, "KHAC")).andExpect(status().isCreated());
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DEN", "2026-07-01", b.getId(), "CHU_HO")).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("AC-008C: truy vấn trước/sau D phản ánh đúng hai thời điểm (chuyển hộ A → B)")
    void ac008c_haiThoiDiem() throws Exception {
        HoDan a = taoHo("HD204", "C-204");
        HoDan b = taoHo("HD205", "C-205");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, a.getId(), "Người Chuyển Hộ", "001090000204", "CON", "2026-01-01");
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DI", "2026-09-15", null, null)).andExpect(status().isCreated());
        goi(POST("/api/v1/bien-dong"), t, bd(nk, "CHUYEN_DEN", "2026-09-15", b.getId(), "KHAC")).andExpect(status().isCreated());
        String xem = dangNhap("xem01");
        goi(GET("/api/v1/ho-dan/" + a.getId() + "/nhan-khau?ngay=2026-09-14"), xem, null).andExpect(jsonPath("$.thanhVien.length()").value(1));
        goi(GET("/api/v1/ho-dan/" + b.getId() + "/nhan-khau?ngay=2026-09-14"), xem, null).andExpect(jsonPath("$.thanhVien.length()").value(0));
        goi(GET("/api/v1/ho-dan/" + a.getId() + "/nhan-khau?ngay=2026-09-15"), xem, null).andExpect(jsonPath("$.thanhVien.length()").value(0));
        goi(GET("/api/v1/ho-dan/" + b.getId() + "/nhan-khau?ngay=2026-09-15"), xem, null)
                .andExpect(jsonPath("$.thanhVien.length()").value(1)).andExpect(jsonPath("$.thanhVien[0].quanHe").value("KHAC"));
        goi(GET("/api/v1/bien-dong?nhanKhauId=" + nk), xem, null).andExpect(jsonPath("$.tongSo").value(3));
        // Tài khoản chỉ xem không ghi được biến động
        goi(POST("/api/v1/bien-dong"), xem, bd(nk, "CHUYEN_DI", "2026-12-01", null, null)).andExpect(status().isForbidden());
    }

    static Map<String, Object> bd(long nk, String loai, String ngay, Long hoMoi, String quanHe) {
        Map<String, Object> m = new HashMap<>();
        m.put("nhanKhauId", nk);
        m.put("loai", loai);
        m.put("ngayHieuLuc", ngay);
        if (hoMoi != null) m.put("hoDanMoiId", hoMoi);
        if (quanHe != null) m.put("quanHeMoi", quanHe);
        m.put("lyDo", "Kiểm thử");
        return m;
    }
}
