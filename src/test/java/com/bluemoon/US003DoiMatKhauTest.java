package com.bluemoon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-003 Đổi mật khẩu")
class US003DoiMatKhauTest extends KiemThuCoSo {

    private static final String MOI = "mat khau moi 2026";

    @Test
    @DisplayName("AC-003A: đúng mật khẩu hiện tại → lưu băm mới, mật khẩu cũ hết dùng, phiên cũ bị hủy")
    void ac003A() throws Exception {
        String t = dangNhap("bqt01");
        String t2 = dangNhap("bqt01"); // phiên thứ hai
        goi(PUT("/api/v1/tai-khoan/me/mat-khau"), t, Map.of("matKhauHienTai", MK, "matKhauMoi", MOI, "xacNhanMatKhauMoi", MOI))
                .andExpect(status().isOk());
        goi(GET("/api/v1/tai-khoan/me"), t, null).andExpect(status().isUnauthorized());
        goi(GET("/api/v1/tai-khoan/me"), t2, null).andExpect(status().isUnauthorized());
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "bqt01", "matKhau", MK)).andExpect(status().isUnauthorized());
        dangNhap("bqt01", MOI);
        assertThat(nguoiDungRepo.findByTenDangNhap("bqt01").orElseThrow().getMatKhau()).startsWith("$2").doesNotContain(MOI);
    }

    @Test
    @DisplayName("AC-003B: sai mật khẩu hiện tại hoặc xác nhận không khớp → báo lỗi, giữ mật khẩu cũ")
    void ac003B() throws Exception {
        String t = dangNhap("bqt01");
        goi(PUT("/api/v1/tai-khoan/me/mat-khau"), t, Map.of("matKhauHienTai", "sai mat khau 123", "matKhauMoi", MOI, "xacNhanMatKhauMoi", MOI))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.matKhauHienTai").exists());
        goi(PUT("/api/v1/tai-khoan/me/mat-khau"), t, Map.of("matKhauHienTai", MK, "matKhauMoi", MOI, "xacNhanMatKhauMoi", MOI + "x"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.xacNhanMatKhauMoi").exists());
        goi(PUT("/api/v1/tai-khoan/me/mat-khau"), t, Map.of("matKhauHienTai", MK, "matKhauMoi", "ngan", "xacNhanMatKhauMoi", "ngan"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.matKhauMoi").exists());
        goi(GET("/api/v1/tai-khoan/me"), t, null).andExpect(status().isOk()); // phiên vẫn còn
        dangNhap("bqt01", MK);
    }

    @Test
    @DisplayName("AC-003C: không có API đổi mật khẩu tài khoản khác; gửi kèm id/tên người khác bị từ chối")
    void ac003C() throws Exception {
        String t = dangNhap("xem01");
        goi(PUT("/api/v1/tai-khoan/" + id("bqt01") + "/mat-khau"), t, Map.of("matKhauHienTai", MK, "matKhauMoi", MOI, "xacNhanMatKhauMoi", MOI))
                .andExpect(status().is4xxClientError());
        String body = "{\"id\":" + id("bqt01") + ",\"matKhauHienTai\":\"" + MK + "\",\"matKhauMoi\":\"" + MOI + "\",\"xacNhanMatKhauMoi\":\"" + MOI + "\"}";
        goi(PUT("/api/v1/tai-khoan/me/mat-khau"), t, body)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.ma_loi").value("TRUONG_KHONG_DUOC_PHEP"));
        dangNhap("bqt01", MK); // mật khẩu bqt01 không đổi
    }
}
