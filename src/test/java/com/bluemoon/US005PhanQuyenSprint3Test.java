package com.bluemoon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Quyền THU_TIEN (S3-08, S3-08B, AC-005B mở rộng – mapping đề xuất, chờ nhóm chốt D13). */
class US005PhanQuyenSprint3Test extends KiemThuCoSo {

    @Test
    @DisplayName("Gán THU_TIEN thì tự kèm KHOAN_THU_XEM; người không có THU_TIEN bị 403 khi thu tiền")
    void thuTienKeoTheoXem() throws Exception {
        String qt = dangNhap("admin");
        long id = id("bqt01");
        goi(PUT("/api/v1/tai-khoan/" + id + "/vai-tro"), qt,
                Map.of("vaiTro", "THANH_VIEN_BQT", "danhSachQuyen", java.util.List.of("THU_TIEN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.danhSachQuyen").value(org.hamcrest.Matchers.containsInAnyOrder("THU_TIEN", "KHOAN_THU_XEM")));
        goi(POST("/api/v1/thu-phi"), dangNhap("phi01"), Map.of("bangKeId", 1, "soTien", 1, "hinhThuc", "TIEN_MAT", "maThaoTac", "abcdefgh1"))
                .andExpect(status().isForbidden());
        goi(GET("/api/v1/ky-thu"), dangNhap("xemphi01"), null).andExpect(status().isOk());
        goi(POST("/api/v1/ky-thu/2026-11/du-thao"), dangNhap("thu01"), null).andExpect(status().isForbidden());
    }
}
