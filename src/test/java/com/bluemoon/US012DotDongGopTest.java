package com.bluemoon;

import com.bluemoon.model.GiaoDichDongGop;
import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-012 Đợt đóng góp tự nguyện – AC-012A…C (S2-20, S2-22). */
class US012DotDongGopTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-012A: đủ tên, mục đích, thời gian → đợt tự nguyện có mã riêng")
    void ac012a_taoDot() throws Exception {
        String t = dangNhap("phi01");
        int nam = LocalDate.now().getYear();
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ Trung thu", LocalDate.now(), LocalDate.now().plusDays(10)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maDot").value("DOT-" + nam + "-01"))
                .andExpect(jsonPath("$.laTuNguyen").value(true))
                .andExpect(jsonPath("$.trangThaiHienThi").value("DANG_MO"));
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ Tết", LocalDate.now(), LocalDate.now()))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.maDot").value("DOT-" + nam + "-02"));
        goi(POST("/api/v1/dot-dong-gop"), t, Map.of("ten", "", "mucDich", "", "tuNgay", "2026-01-01", "denNgay", "2026-01-02"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.ten").value("Vui lòng nhập tên đợt đóng góp tự nguyện."))
                .andExpect(jsonPath("$.loi_truong.mucDich").exists());
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Sai ngày", LocalDate.now(), LocalDate.now().minusDays(1)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.denNgay").value("Ngày kết thúc không được nhỏ hơn ngày bắt đầu."));
        goi(POST("/api/v1/dot-dong-gop"), dangNhap("bqt01"), dot("Không quyền", LocalDate.now(), LocalDate.now()))
                .andExpect(status().isForbidden());
        assertThat(dotRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-012B: hộ chưa tham gia, đợt mở hoặc đã qua ngày kết thúc → không có khoản nợ nào")
    void ac012b_khongSinhNo() throws Exception {
        taoHo("HD501", "C-501");
        String t = dangNhap("phi01");
        long id = json(goi(POST("/api/v1/dot-dong-gop"), t, dot("Đợt đã qua", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)))
                .andExpect(status().isCreated())).get("id").asLong();
        goi(GET("/api/v1/dot-dong-gop/" + id), t, null)
                .andExpect(jsonPath("$.trangThaiHienThi").value("QUA_HAN"))
                .andExpect(jsonPath("$.nhanDongGop").value(false))
                .andExpect(jsonPath("$.soHoThamGia").value(0))
                .andExpect(jsonPath("$.tongDaNhan").value(0));
        assertThat(giaoDichRepo.count()).isZero();
        // Không có API/bảng công nợ cho đợt tự nguyện
        goi(GET("/api/v1/dot-dong-gop/" + id + "/cong-no"), t, null).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("AC-012C: đợt đã có giao dịch → không xóa được, chỉ kết thúc; đợt chưa có giao dịch xóa được")
    void ac012c_khongXoaKhiCoGiaoDich() throws Exception {
        HoDan h = taoHo("HD502", "C-502");
        String t = dangNhap("phi01");
        long id = json(goi(POST("/api/v1/dot-dong-gop"), t, dot("Có giao dịch", LocalDate.now(), LocalDate.now().plusDays(5)))).get("id").asLong();
        GiaoDichDongGop g = new GiaoDichDongGop();
        g.setDotDongGop(dotRepo.findById(id).orElseThrow());
        g.setHoDan(h);
        g.setSoTien(new BigDecimal("100000"));
        g.setThoiDiemNop(LocalDateTime.now());
        g.setMaThaoTac("TEST-001");
        giaoDichRepo.save(g);

        goi(GET("/api/v1/dot-dong-gop/" + id), t, null).andExpect(jsonPath("$.duocXoa").value(false))
                .andExpect(jsonPath("$.soHoThamGia").value(1));
        goi(DELETE("/api/v1/dot-dong-gop/" + id), t, null).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("DOT_DA_CO_GIAO_DICH"));
        assertThat(dotRepo.existsById(id)).isTrue();
        goi(PUT("/api/v1/dot-dong-gop/" + id + "/ket-thuc"), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_KET_THUC")).andExpect(jsonPath("$.nhanDongGop").value(false));
        goi(PUT("/api/v1/dot-dong-gop/" + id + "/ket-thuc"), t, null).andExpect(status().isConflict());

        long rong = json(goi(POST("/api/v1/dot-dong-gop"), t, dot("Tạo nhầm", LocalDate.now(), LocalDate.now()))).get("id").asLong();
        goi(DELETE("/api/v1/dot-dong-gop/" + rong), t, null).andExpect(status().isNoContent());
        assertThat(dotRepo.existsById(rong)).isFalse();
    }

    private static Map<String, Object> dot(String ten, LocalDate tu, LocalDate den) {
        return Map.of("ten", ten, "mucDich", "Mục đích " + ten, "tuNgay", tu.toString(), "denNgay", den.toString());
    }
}
