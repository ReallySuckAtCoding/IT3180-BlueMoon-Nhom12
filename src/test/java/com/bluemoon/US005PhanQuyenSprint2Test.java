package com.bluemoon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-005 hồi quy với API Sprint 2: quyền khoản thu tách khỏi quyền hộ dân (S2-23, ma trận quyền Sprint 2). */
class US005PhanQuyenSprint2Test extends KiemThuCoSo {

    @Test
    @DisplayName("Quyền khoản thu và quyền dân cư độc lập; gọi API trực tiếp ngoài quyền bị 403, dữ liệu không đổi")
    void tachQuyen() throws Exception {
        String phi = dangNhap("phi01"), bqt = dangNhap("bqt01"), admin = dangNhap("admin");
        goi(GET("/api/v1/ho-dan"), phi, null).andExpect(status().isForbidden());
        goi(GET("/api/v1/nhan-khau"), phi, null).andExpect(status().isForbidden());
        goi(GET("/api/v1/dot-dong-gop"), bqt, null).andExpect(status().isForbidden());
        goi(POST("/api/v1/dot-dong-gop"), bqt, Map.of("ten", "x", "mucDich", "y", "tuNgay", "2026-12-01", "denNgay", "2026-12-02"))
                .andExpect(status().isForbidden());
        goi(GET("/api/v1/loai-phi"), admin, null).andExpect(status().isOk());
        goi(GET("/api/v1/nhan-khau"), admin, null).andExpect(status().isOk());
        assertThat(dotRepo.count()).isZero();
    }

    @Test
    @DisplayName("Quản trị gán quyền khoản thu mới; danh mục quyền có 5 quyền (Sprint 3 thêm THU_TIEN); phiên đích bị hủy sau khi đổi quyền")
    void ganQuyenMoi() throws Exception {
        String admin = dangNhap("admin");
        goi(GET("/api/v1/danh-muc/phan-quyen"), admin, null).andExpect(jsonPath("$.quyen.length()").value(5));
        String cu = dangNhap("bqt01");
        goi(PUT("/api/v1/tai-khoan/" + id("bqt01") + "/vai-tro"), admin,
                Map.of("vaiTro", "THANH_VIEN_BQT", "danhSachQuyen", List.of("HO_DAN_SUA", "KHOAN_THU_XEM")))
                .andExpect(status().isOk());
        goi(GET("/api/v1/ho-dan"), cu, null).andExpect(status().isUnauthorized());
        String moi = dangNhap("bqt01");
        goi(GET("/api/v1/dot-dong-gop"), moi, null).andExpect(status().isOk());
        goi(POST("/api/v1/dot-dong-gop"), moi, Map.of("ten", "x", "mucDich", "y", "tuNgay", "2026-12-01", "denNgay", "2026-12-02"))
                .andExpect(status().isForbidden());
    }
}
