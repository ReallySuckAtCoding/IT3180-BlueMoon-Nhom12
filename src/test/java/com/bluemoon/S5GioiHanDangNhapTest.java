package com.bluemoon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Sprint 5 – giới hạn số lần đăng nhập sai")
class S5GioiHanDangNhapTest extends KiemThuCoSo {

    private void dangNhapSai(String ten) throws Exception {
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", ten, "matKhau", "sai-mat-khau-123"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Sai 5 lần liên tiếp thì bị tạm chặn, kể cả khi nhập đúng mật khẩu; tài khoản khác không ảnh hưởng")
    void chanSau5Lan() throws Exception {
        taoNguoiDung("dotest01", com.bluemoon.model.VaiTro.QUAN_TRI, com.bluemoon.model.TrangThaiTaiKhoan.HOAT_DONG, java.util.Set.of());
        for (int i = 0; i < 5; i++) dangNhapSai("dotest01");
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "DOTEST01", "matKhau", MK))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.ma_loi").value("DANG_NHAP_SAI_QUA_NHIEU"));
        dangNhap("bqt01");
    }

    @Test
    @DisplayName("Đăng nhập đúng trước lần thứ 5 thì đếm lại từ đầu")
    void dangNhapDungXoaBoDem() throws Exception {
        for (int vong = 0; vong < 2; vong++) {
            for (int i = 0; i < 4; i++) dangNhapSai("xem01");
            dangNhap("xem01");
        }
    }
}
