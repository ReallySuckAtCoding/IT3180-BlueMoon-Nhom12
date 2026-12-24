package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-016 Ghi nhận đóng góp tự nguyện – AC-016A…D (S3-18, S3-20). */
class US016DongGopTuNguyenTest extends KiemThuCoSo {

    private long taoDot(LocalDate tu, LocalDate den) throws Exception {
        return json(goi(POST("/api/v1/dot-dong-gop"), dangNhap("phi01"),
                Map.of("ten", "Quỹ khuyến học", "mucDich", "Khen thưởng học sinh", "tuNgay", tu.toString(), "denNgay", den.toString()))
                .andExpect(status().isCreated())).get("id").asLong();
    }

    private static Map<String, Object> gop(long dot, Long ho, Object soTien, String ma) {
        Map<String, Object> m = new HashMap<>();
        m.put("dotDongGopId", dot);
        m.put("hoDanId", ho);
        m.put("soTien", soTien);
        m.put("hinhThuc", "TIEN_MAT");
        m.put("nguoiNop", "Người nộp thử");
        m.put("maThaoTac", ma);
        return m;
    }

    private static String ma() {
        return java.util.UUID.randomUUID().toString();
    }

    @Test
    @DisplayName("AC-016A: đợt đang mở, 100.000 đ → giao dịch + phiếu thu tự nguyện, tổng đợt tăng")
    void ac016a_ghiNhan() throws Exception {
        HoDan h = taoHo("HD601", "C-601");
        long dot = taoDot(LocalDate.now(), LocalDate.now().plusDays(10));
        String t = dangNhap("thu01");
        goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), 100000, ma()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.loai").value("TU_NGUYEN"))
                .andExpect(jsonPath("$.soPhieu").value(org.hamcrest.Matchers.matchesPattern("PT-\\d{6}-\\d{5}")))
                .andExpect(jsonPath("$.tongTien").value(100000))
                .andExpect(jsonPath("$.tongTienBangChu").value("Một trăm nghìn đồng"))
                .andExpect(jsonPath("$.maHo").value("HD601"))
                .andExpect(jsonPath("$.daGhiTruoc").value(false));
        goi(GET("/api/v1/dot-dong-gop/" + dot), t, null)
                .andExpect(jsonPath("$.tongDaNhan").value(100000))
                .andExpect(jsonPath("$.soHoThamGia").value(1));
        assertThat(giaoDichRepo.count()).isEqualTo(1);
        assertThat(phieuThuRepo.count()).isEqualTo(1);
        assertThat(nhatKyRepo.findAll()).anyMatch(n -> n.getHanhDong().equals("GHI_NHAN_DONG_GOP"));
        // Không có THU_TIEN → 403
        goi(POST("/api/v1/dong-gop"), dangNhap("phi01"), gop(dot, h.getId(), 100000, ma())).andExpect(status().isForbidden());
        goi(POST("/api/v1/dong-gop"), dangNhap("xemphi01"), gop(dot, h.getId(), 100000, ma())).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-016B: hộ chưa đóng hiển thị 'Chưa ghi nhận đóng góp', không có nợ; hộ đóng 2 lần được phép")
    void ac016b_danhSachHo() throws Exception {
        HoDan a = taoHo("HD611", "C-611");
        taoHo("HD612", "C-612");
        long dot = taoDot(LocalDate.now(), LocalDate.now().plusDays(10));
        String t = dangNhap("thu01");
        goi(GET("/api/v1/dot-dong-gop/" + dot + "/ho"), t, null)
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].trangThai").value("CHUA_GHI_NHAN"))
                .andExpect(jsonPath("$.items[0].soNo").doesNotExist());
        goi(POST("/api/v1/dong-gop"), t, gop(dot, a.getId(), 50000, ma())).andExpect(status().isCreated());
        goi(POST("/api/v1/dong-gop"), t, gop(dot, a.getId(), 70000, ma())).andExpect(status().isCreated());
        goi(GET("/api/v1/dot-dong-gop/" + dot + "/ho"), t, null)
                .andExpect(jsonPath("$.items[0].maHo").value("HD611"))
                .andExpect(jsonPath("$.items[0].trangThai").value("DA_DONG_GOP"))
                .andExpect(jsonPath("$.items[0].soLan").value(2))
                .andExpect(jsonPath("$.items[0].tongDaDong").value(120000))
                .andExpect(jsonPath("$.items[1].trangThai").value("CHUA_GHI_NHAN"))
                .andExpect(jsonPath("$.items[1].tongDaDong").value(0));
    }

    @Test
    @DisplayName("AC-016C: số tiền 0, âm, số lẻ hoặc thiếu hộ → 400, không ghi giao dịch; cùng mã thao tác trả phiếu cũ")
    void ac016c_duLieuSai() throws Exception {
        HoDan h = taoHo("HD621", "C-621");
        long dot = taoDot(LocalDate.now(), LocalDate.now().plusDays(10));
        String t = dangNhap("thu01");
        for (Object sai : List.of(0, -5, 1000.5)) {
            goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), sai, ma()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.loi_truong.soTien").exists());
        }
        goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), 0, ma()))
                .andExpect(jsonPath("$.loi_truong.soTien").value("Số tiền đóng góp tự nguyện phải lớn hơn 0 đồng."));
        goi(POST("/api/v1/dong-gop"), t, gop(dot, null, 10000, ma()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.hoDanId").value("Vui lòng chọn hộ gia đình đóng góp."));
        assertThat(giaoDichRepo.count()).isZero();
        String m = ma();
        String soPhieu = json(goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), 20000, m)).andExpect(status().isCreated()))
                .get("soPhieu").asText();
        goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), 20000, m))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhieu").value(soPhieu))
                .andExpect(jsonPath("$.daGhiTruoc").value(true));
        assertThat(giaoDichRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC-016D: đợt đã kết thúc (thủ công hoặc quá ngày) → 409, không tạo giao dịch")
    void ac016d_dotKetThuc() throws Exception {
        HoDan h = taoHo("HD631", "C-631");
        long dot = taoDot(LocalDate.now(), LocalDate.now().plusDays(10));
        goi(PUT("/api/v1/dot-dong-gop/" + dot + "/ket-thuc"), dangNhap("phi01"), null).andExpect(status().isOk());
        String t = dangNhap("thu01");
        goi(POST("/api/v1/dong-gop"), t, gop(dot, h.getId(), 100000, ma()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("DOT_DA_KET_THUC"))
                .andExpect(jsonPath("$.thong_bao").value("Đợt vận động này đã kết thúc, hệ thống ngừng tiếp nhận đóng góp bổ sung."));
        long qua = taoDotCu("Quỹ khuyến học 2025", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 1, 31)); // Sprint 5 (LG-19)
        goi(POST("/api/v1/dong-gop"), t, gop(qua, h.getId(), 100000, ma()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("DOT_DA_KET_THUC"));
        assertThat(giaoDichRepo.count()).isZero();
        assertThat(phieuThuRepo.count()).isZero();
    }
}
