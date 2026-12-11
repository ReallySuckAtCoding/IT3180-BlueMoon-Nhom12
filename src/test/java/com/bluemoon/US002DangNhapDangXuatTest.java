package com.bluemoon;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-002 Đăng nhập và đăng xuất")
class US002DangNhapDangXuatTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-002A: tài khoản hoạt động nhập đúng thông tin nhận phiên hợp lệ và vào khu vực được cấp quyền")
    void ac002A() throws Exception {
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "BQT01", "matKhau", MK))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.hetHanLuc").isNotEmpty())
                .andExpect(jsonPath("$.nguoiDung.vaiTro").value("THANH_VIEN_BQT"))
                .andExpect(jsonPath("$.nguoiDung.matKhau").doesNotExist());
        String t = dangNhap("bqt01");
        goi(GET("/api/v1/ho-dan"), t, null).andExpect(status().isOk());
        goi(GET("/api/v1/tai-khoan/me"), t, null).andExpect(status().isOk()).andExpect(jsonPath("$.tenDangNhap").value("bqt01"));
    }

    @Test
    @DisplayName("AC-002B: sai thông tin hoặc tài khoản bị khóa không tạo phiên, có thông báo phù hợp")
    void ac002B() throws Exception {
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "bqt01", "matKhau", "sai-mat-khau-123"))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("SAI_THONG_TIN_DANG_NHAP"))
                .andExpect(jsonPath("$.token").doesNotExist());
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "khong.ton.tai", "matKhau", MK))
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("SAI_THONG_TIN_DANG_NHAP"));
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "khoa01", "matKhau", MK))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.ma_loi").value("TAI_KHOAN_BI_KHOA"))
                .andExpect(jsonPath("$.token").doesNotExist());
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "", "matKhau", ""))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.tenDangNhap").exists());
    }

    @Test
    @DisplayName("AC-002C: sau đăng xuất, token cũ nhận 401 và không có dữ liệu nghiệp vụ")
    void ac002C_dangXuat() throws Exception {
        String t = dangNhap("bqt01");
        goi(POST("/api/v1/auth/dang-xuat"), t, null).andExpect(status().isOk());
        goi(GET("/api/v1/ho-dan"), t, null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("PHIEN_HET_HAN"))
                .andExpect(jsonPath("$.items").doesNotExist());
    }

    @Test
    @DisplayName("AC-002C: token hết hạn hoặc bị sửa đều bị từ chối 401")
    void ac002C_hetHanVaSua() throws Exception {
        var khoa = Keys.hmacShaKeyFor("khoa-chi-dung-cho-kiem-thu-tu-dong-0123456789abcdef".getBytes(StandardCharsets.UTF_8));
        String hetHan = Jwts.builder().subject(String.valueOf(id("bqt01"))).claim("ver", 0)
                .issuedAt(new Date(System.currentTimeMillis() - 3_600_000))
                .expiration(new Date(System.currentTimeMillis() - 60_000)).signWith(khoa).compact();
        goi(GET("/api/v1/ho-dan"), hetHan, null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("PHIEN_HET_HAN"));
        String t = dangNhap("bqt01");
        String biSua = t.substring(0, t.length() - 3) + (t.endsWith("AAA") ? "BBB" : "AAA");
        goi(GET("/api/v1/ho-dan"), biSua, null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("TOKEN_KHONG_HOP_LE"));
        // token giả mạo ký bằng khóa khác, tự nâng vai trò
        var khoaKhac = Keys.hmacShaKeyFor("mot-khoa-khac-hoan-toan-khong-phai-cua-he-thong-xyz".getBytes(StandardCharsets.UTF_8));
        String giaMao = Jwts.builder().subject(String.valueOf(id("xem01"))).claim("ver", 0).claim("vaiTro", "QUAN_TRI")
                .expiration(new Date(System.currentTimeMillis() + 600_000)).signWith(khoaKhac).compact();
        goi(GET("/api/v1/tai-khoan"), giaMao, null).andExpect(status().isUnauthorized());
    }
}
