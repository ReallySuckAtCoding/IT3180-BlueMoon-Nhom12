package com.bluemoon;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.VaiTro;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-004 Quản lý thông tin cá nhân")
class US004HoSoCaNhanTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-004A: lưu họ tên, SĐT, email hợp lệ chỉ cho chính tài khoản; không đổi tên đăng nhập/vai trò")
    void ac004A() throws Exception {
        String t = dangNhap("xem01");
        goi(PUT("/api/v1/tai-khoan/me"), t, Map.of("hoTen", "  Trần Thị Xem  ", "soDienThoai", "0987654321", "email", "xem@vidu.vn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Trần Thị Xem"))
                .andExpect(jsonPath("$.soDienThoai").value("0987654321"))
                .andExpect(jsonPath("$.tenDangNhap").value("xem01"))
                .andExpect(jsonPath("$.vaiTro").value("THANH_VIEN_BQT"));
        goi(GET("/api/v1/tai-khoan/me"), t, null).andExpect(jsonPath("$.email").value("xem@vidu.vn"));
        assertThat(nguoiDungRepo.findByTenDangNhap("bqt01").orElseThrow().getHoTen()).isEqualTo("Người dùng bqt01");
    }

    @Test
    @DisplayName("AC-004B: SĐT/email sai định dạng hoặc họ tên rỗng → lỗi theo trường, không lưu")
    void ac004B() throws Exception {
        String t = dangNhap("xem01");
        goi(PUT("/api/v1/tai-khoan/me"), t, Map.of("hoTen", "Tên mới", "soDienThoai", "12345", "email", "khong-phai-email"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.soDienThoai").exists())
                .andExpect(jsonPath("$.loi_truong.email").exists());
        goi(PUT("/api/v1/tai-khoan/me"), t, Map.of("hoTen", "   "))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.hoTen").exists());
        assertThat(nguoiDungRepo.findByTenDangNhap("xem01").orElseThrow().getHoTen()).isEqualTo("Người dùng xem01");
    }

    @Test
    @DisplayName("AC-004C: sửa request để đổi vai trò, tên đăng nhập hoặc hồ sơ người khác bị từ chối")
    void ac004C() throws Exception {
        String t = dangNhap("xem01");
        goi(PUT("/api/v1/tai-khoan/me"), t, "{\"hoTen\":\"X\",\"vaiTro\":\"QUAN_TRI\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.ma_loi").value("TRUONG_KHONG_DUOC_PHEP"));
        goi(PUT("/api/v1/tai-khoan/me"), t, "{\"hoTen\":\"X\",\"tenDangNhap\":\"admin2\"}")
                .andExpect(status().isBadRequest());
        goi(PUT("/api/v1/tai-khoan/me"), t, "{\"hoTen\":\"X\",\"danhSachQuyen\":[\"HO_DAN_SUA\"]}")
                .andExpect(status().isBadRequest());
        goi(PUT("/api/v1/tai-khoan/me"), t, "{\"id\":" + id("bqt01") + ",\"hoTen\":\"X\"}")
                .andExpect(status().isBadRequest());
        goi(GET("/api/v1/tai-khoan/" + id("bqt01")), t, null).andExpect(status().isForbidden());
        NguoiDung n = nguoiDungRepo.findByTenDangNhap("xem01").orElseThrow();
        assertThat(n.getVaiTro()).isEqualTo(VaiTro.THANH_VIEN_BQT);
        assertThat(n.getHoTen()).isEqualTo("Người dùng xem01");
    }
}
