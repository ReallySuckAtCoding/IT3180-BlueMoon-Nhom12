package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.security.JwtUtils;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 5 – Phần 01 (bảo mật, hộ dân): LG-01 khóa JWT mặc định, LG-10 hộ chồng lấn cùng căn. */
class S5BaoMatHoDanTest extends KiemThuCoSo {

    private static final String KHOA_CU = "chi-dung-cho-may-dev-hay-doi-bang-bien-moi-truong-0123456789";

    @Test
    @DisplayName("LG-01: không đặt khóa → khóa ngẫu nhiên; khóa cũ đã công khai hoặc khóa ngắn → dừng khởi động")
    void lg01_khoaJwt() {
        JwtUtils a = new JwtUtils("", 15);
        JwtUtils b = new JwtUtils(null, 15);
        assertThat(a.dungKhoaTamThoi()).isTrue();
        assertThat(b.dungKhoaTamThoi()).isTrue();
        assertThatThrownBy(() -> new JwtUtils(KHOA_CU, 15)).isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("khóa mặc định cũ");
        assertThatThrownBy(() -> new JwtUtils("ngan-qua", 15)).isInstanceOf(IllegalStateException.class);
        assertThat(new JwtUtils("mot-khoa-du-dai-cho-kiem-thu-0123456789abcdef", 15).dungKhoaTamThoi()).isFalse();
    }

    @Test
    @DisplayName("LG-01: token tự ký bằng khóa mặc định cũ không truy cập được API quản trị (401)")
    void lg01_tokenGiaMao() throws Exception {
        String gia = Jwts.builder().subject(String.valueOf(id("admin"))).claim("tdn", "admin").claim("vaiTro", "QUAN_TRI")
                .claim("quyen", List.of("HO_DAN_XEM", "HO_DAN_SUA")).claim("ver", 0)
                .issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + 600_000))
                .signWith(Keys.hmacShaKeyFor(KHOA_CU.getBytes(StandardCharsets.UTF_8))).compact();
        goi(GET("/api/v1/tai-khoan"), gia, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("LG-10: hộ cũ ngừng từ ngày tương lai → không tạo được hộ mới bắt đầu trước ngày đó; căn vẫn hiện hộ cũ")
    void lg10_khongChongLan() throws Exception {
        HoDan cu = taoHo("HD701", "A-701");
        long canId = cu.getCanHo().getId();
        String t = dangNhap("bqt01");
        LocalDate ngung = LocalDate.now().plusMonths(6).withDayOfMonth(1);
        goi(PUT("/api/v1/ho-dan/" + cu.getId() + "/ngung-hieu-luc"), t, Map.of("ngayNgung", ngung.toString(), "lyDo", "Bán căn"))
                .andExpect(status().isOk());
        // Căn chưa trống: hộ cũ còn cư trú đến hết ngày trước ngày ngừng
        goi(GET("/api/v1/can-ho/" + canId), t, null).andExpect(jsonPath("$.maHoHienHanh").value("HD701"));
        goi(GET("/api/v1/can-ho?conTrong=true&tuKhoa=A-701"), t, null).andExpect(jsonPath("$.items.length()").value(0));
        // Tái hiện LG-10: tạo hộ mới bắt đầu từ ngày đã qua → 409, thông báo ngày dd/MM/yyyy (LG-12)
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD702", "tenChuHo", "Chủ mới", "canHoId", canId, "ngayBatDau", "2026-03-01"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("HO_CHONG_LAN_THOI_GIAN"))
                .andExpect(jsonPath("$.thong_bao").value(org.hamcrest.Matchers.containsString(
                        ngung.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")))));
        // Ngày trước ngày ngừng 1 hôm vẫn chồng
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD702", "tenChuHo", "Chủ mới", "canHoId", canId, "ngayBatDau", ngung.minusDays(1).toString()))
                .andExpect(status().isConflict());
        // Đúng ngày ngừng của hộ cũ → hợp lệ
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD702", "tenChuHo", "Chủ mới", "canHoId", canId, "ngayBatDau", ngung.toString()))
                .andExpect(status().isCreated());
        assertThat(hoDanRepo.findByCanHoIdOrderByNgayBatDauDesc(canId)).hasSize(2);
    }

    @Test
    @DisplayName("LG-10: hộ mới lùi ngày bắt đầu trước khoảng cư trú của hộ cũ cũng bị chặn; căn có hộ chưa ngừng → CAN_HO_DA_CO_HO")
    void lg10_hoMoiLuiNgay() throws Exception {
        HoDan cu = taoHo("HD703", "A-703");
        String t = dangNhap("bqt01");
        long canId = cu.getCanHo().getId();
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD704", "tenChuHo", "X", "canHoId", canId, "ngayBatDau", "2026-06-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("CAN_HO_DA_CO_HO"));
        goi(PUT("/api/v1/ho-dan/" + cu.getId() + "/ngung-hieu-luc"), t, Map.of("ngayNgung", "2026-02-01", "lyDo", "Chuyển đi"))
                .andExpect(status().isOk());
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD704", "tenChuHo", "X", "canHoId", canId, "ngayBatDau", "2026-01-15"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("HO_CHONG_LAN_THOI_GIAN"));
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD704", "tenChuHo", "X", "canHoId", canId, "ngayBatDau", "2026-02-01"))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("LG-12: thông báo lỗi ngừng hộ in ngày dd/MM/yyyy, không in yyyy-MM-dd")
    void lg12_dinhDangNgay() throws Exception {
        HoDan h = taoHo("HD705", "A-705");
        String t = dangNhap("bqt01");
        String tb = json(goi(PUT("/api/v1/ho-dan/" + h.getId() + "/ngung-hieu-luc"), t, Map.of("ngayNgung", "2025-12-01", "lyDo", "x"))
                .andExpect(status().isBadRequest())).get("thong_bao").asText();
        assertThat(tb).contains("01/01/2026").doesNotContain("2026-01-01");
        long canId = h.getCanHo().getId();
        String tb2 = json(goi(POST("/api/v1/can-ho/" + canId + "/dien-tich"), t, Map.of("dienTich", 80, "ngayHieuLuc", "2000-01-01"))
                .andExpect(status().isConflict())).get("thong_bao").asText();
        assertThat(tb2).contains("01/01/2026").doesNotContain("2026-01-01");
    }
}
