package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-009 Tạm trú / tạm vắng – AC-009A…C (S2-12, S2-14). */
class US009TamTruTamVangTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-009A: lưu tạm vắng [bắt đầu, kết thúc trống) → hiệu lực theo ngày, hồ sơ gốc giữ nguyên")
    void ac009a_luuKhoang() throws Exception {
        HoDan h = taoHo("HD401", "C-401");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, h.getId(), "Người Tạm Vắng", null, "CON", "2026-01-01");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-11-01", null)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.trangThai").value("DANG_HIEU_LUC"))
                .andExpect(jsonPath("$.maHo").value("HD401"));
        goi(GET("/api/v1/tam-tru-tam-vang?hieuLucNgay=2026-10-31"), t, null).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/tam-tru-tam-vang?hieuLucNgay=2026-11-01&loai=TAM_VANG"), t, null).andExpect(jsonPath("$.tongSo").value(1));
        goi(GET("/api/v1/nhan-khau/" + nk), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.tamTruTamVangHienTai").value("TAM_VANG"))
                .andExpect(jsonPath("$.trangThaiCuTru").value("DANG_CU_TRU"));
        // Có ngày kết thúc trong tương lai: sắp hiệu lực
        long nk2 = themNhanKhau(t, h.getId(), "Người Tạm Trú", null, "KHAC", "2026-01-01");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk2, "TAM_TRU", "2099-01-01", "2099-06-01")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.trangThai").value("SAP_HIEU_LUC"));
    }

    @Test
    @DisplayName("AC-009B: ngày kết thúc trước/bằng ngày bắt đầu hoặc khoảng chồng → báo lỗi, không tạo bản ghi")
    void ac009b_ngaySaiHoacChong() throws Exception {
        HoDan h = taoHo("HD402", "C-402");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, h.getId(), "Người B", null, "CON", "2026-01-01");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-05-10", "2026-05-01")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ma_loi").value("NGAY_KET_THUC_KHONG_HOP_LE"))
                .andExpect(jsonPath("$.loi_truong.denNgay").exists());
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-05-01", "2026-08-01")).andExpect(status().isCreated());
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-07-01", null)).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("KHOANG_CU_TRU_XUNG_DOT"));
        // Trước ngày ghi nhận vào hộ: không thuộc hộ nào
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2025-12-01", "2025-12-20")).andExpect(status().isBadRequest());
        // Sprint 5 (LG-21): khoảng [từ, đến] tính cả ngày kết thúc → 08-01 vẫn thuộc bản ghi trước, chồng nhau
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-08-01", "2026-09-01")).andExpect(status().isConflict());
        // Liền kề từ 08-02 không chồng
        goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-08-02", "2026-09-01")).andExpect(status().isCreated());
        assertThat(tamTruRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-009C: tạm vắng đã kết thúc vẫn có trong lịch sử, hồ sơ nhân khẩu không bị xóa")
    void ac009c_lichSu() throws Exception {
        HoDan h = taoHo("HD403", "C-403");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, h.getId(), "Người C", null, "CON", "2026-01-01");
        long id = json(goi(POST("/api/v1/tam-tru-tam-vang"), t, ttv(nk, "TAM_VANG", "2026-03-01", null))
                .andExpect(status().isCreated())).get("id").asLong();
        goi(PUT("/api/v1/tam-tru-tam-vang/" + id + "/ket-thuc"), t, Map.of("denNgay", "2026-02-01")).andExpect(status().isBadRequest());
        goi(PUT("/api/v1/tam-tru-tam-vang/" + id + "/ket-thuc"), t, Map.of("denNgay", "2026-04-01")).andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("DA_KET_THUC"));
        goi(DELETE("/api/v1/tam-tru-tam-vang/" + id), t, null).andExpect(status().is4xxClientError()); // không có API xóa
        goi(GET("/api/v1/tam-tru-tam-vang?nhanKhauId=" + nk), dangNhap("xem01"), null)
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.items[0].denNgay").value("2026-04-01"));
        goi(GET("/api/v1/nhan-khau/" + nk), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.tamTruTamVang.length()").value(1))
                .andExpect(jsonPath("$.tamTruTamVangHienTai").doesNotExist());
        assertThat(nhanKhauRepo.existsById(nk)).isTrue();
    }

    private static Map<String, Object> ttv(long nk, String loai, String tu, String den) {
        Map<String, Object> m = new HashMap<>();
        m.put("nhanKhauId", nk);
        m.put("loai", loai);
        m.put("tuNgay", tu);
        if (den != null) m.put("denNgay", den);
        m.put("diaChi", "Hà Nội");
        m.put("lyDo", "Kiểm thử");
        return m;
    }
}
