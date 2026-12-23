package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.service.DinhDang;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 5 – Phần 02 (biểu phí, đợt đóng góp, tạm vắng): LG-18, LG-19, LG-20, LG-21, LG-12. */
class S5BieuPhiDotTamVangTest extends KiemThuCoSo {

    private static Map<String, Object> dot(String ten, LocalDate tu, LocalDate den) {
        Map<String, Object> m = new HashMap<>();
        m.put("ten", ten); m.put("mucDich", "Thử Sprint 5"); m.put("tuNgay", tu.toString()); m.put("denNgay", den.toString());
        return m;
    }

    @Test
    @DisplayName("LG-18: xem trước biểu phí thiếu loaiPhiId → 400 THIEU_THAM_SO, không phải 500")
    void lg18_thieuThamSo() throws Exception {
        goi(GET("/api/v1/bieu-phi/xem-truoc"), dangNhap("phi01"), null)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ma_loi").value("THIEU_THAM_SO"))
                .andExpect(jsonPath("$.loi_truong.loaiPhiId").exists());
    }

    @Test
    @DisplayName("LG-19: không tạo đợt kết thúc trước hôm nay hoặc bắt đầu lùi quá 30 ngày; đợt hợp lệ ở trạng thái Đang mở")
    void lg19_ngayDot() throws Exception {
        String t = dangNhap("phi01");
        LocalDate hn = LocalDate.now();
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Đợt năm 2000", LocalDate.of(2000, 1, 1), LocalDate.of(2000, 1, 31)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.denNgay").exists());
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Đợt lùi xa", hn.minusDays(31), hn.plusDays(5)))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.tuNgay").exists());
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Đợt lùi 30 ngày", hn.minusDays(30), hn))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.trangThaiHienThi").value("DANG_MO"));
    }

    @Test
    @DisplayName("LG-20: đợt trùng tên (không phân biệt hoa thường, khoảng trắng) và giao khoảng ngày bị chặn 409")
    void lg20_dotTrung() throws Exception {
        String t = dangNhap("phi01");
        LocalDate hn = LocalDate.now();
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ Tết 2027", hn, hn.plusDays(30))).andExpect(status().isCreated());
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ Tết 2027", hn, hn.plusDays(30)))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("DOT_DONG_GOP_TRUNG"));
        goi(POST("/api/v1/dot-dong-gop"), t, dot("  quỹ   tết 2027 ", hn.plusDays(10), hn.plusDays(40)))
                .andExpect(status().isConflict());
        // Cùng tên nhưng không giao thời gian → được (ví dụ đợt hằng năm)
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ Tết 2027", hn.plusDays(31), hn.plusDays(60))).andExpect(status().isCreated());
        // Khác tên cùng thời gian → được
        goi(POST("/api/v1/dot-dong-gop"), t, dot("Quỹ khuyến học", hn, hn.plusDays(30))).andExpect(status().isCreated());
        assertThat(dotRepo.count()).isEqualTo(3);
    }

    @Test
    @DisplayName("LG-21: tạm vắng đúng 1 ngày (từ = đến) ghi được, hiệu lực đúng ngày đó, chặn chồng ngày đó")
    void lg21_tamVangMotNgay() throws Exception {
        HoDan h = taoHo("HD901", "E-901");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, h.getId(), "Người tạm vắng", null, "CHU_HO", "2026-01-01");
        Map<String, Object> b = new HashMap<>();
        b.put("nhanKhauId", nk); b.put("loai", "TAM_VANG"); b.put("tuNgay", "2026-12-20"); b.put("denNgay", "2026-12-20");
        b.put("diaChi", "Hải Phòng"); b.put("lyDo", "Đi công tác 1 ngày");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, b).andExpect(status().isCreated());
        goi(GET("/api/v1/tam-tru-tam-vang?hieuLucNgay=2026-12-20"), t, null).andExpect(jsonPath("$.tongSo").value(1));
        goi(GET("/api/v1/tam-tru-tam-vang?hieuLucNgay=2026-12-21"), t, null).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/tam-tru-tam-vang?hieuLucNgay=2026-12-19"), t, null).andExpect(jsonPath("$.tongSo").value(0));
        b.put("tuNgay", "2026-12-20"); b.put("denNgay", "2026-12-22");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, b).andExpect(status().isConflict());
        b.put("tuNgay", "2026-12-21"); b.put("denNgay", "2026-12-22");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, b).andExpect(status().isCreated());
        // Đến trước từ → vẫn 400, thông báo ngày dd/MM/yyyy
        b.put("tuNgay", "2026-12-25"); b.put("denNgay", "2026-12-24");
        goi(POST("/api/v1/tam-tru-tam-vang"), t, b).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.thong_bao").value(org.hamcrest.Matchers.containsString("25/12/2026")));
    }

    @Test
    @DisplayName("LG-12: thông báo của biểu phí, đợt đóng góp, nhân khẩu, biến động đều in ngày dd/MM/yyyy và không lộ mã yêu cầu")
    void lg12_ngayTrongThongBaoKhac() throws Exception {
        LocalDate mai = LocalDate.now().plusDays(1);
        HoDan h = taoHo("HD902", "E-902");
        long dot = json(goi(POST("/api/v1/dot-dong-gop"), dangNhap("phi01"), dot("Đợt chưa mở", mai, mai.plusDays(10)))
                .andExpect(status().isCreated())).get("id").asLong();
        Map<String, Object> gop = new HashMap<>();
        gop.put("dotDongGopId", dot); gop.put("hoDanId", h.getId()); gop.put("soTien", 50000);
        gop.put("hinhThuc", "TIEN_MAT"); gop.put("maThaoTac", java.util.UUID.randomUUID().toString());
        kiemThongBao(goi(POST("/api/v1/dong-gop"), dangNhap("thu01"), gop).andExpect(status().isConflict()), DinhDang.ngay(mai));

        Map<String, Object> nk = new HashMap<>();
        nk.put("hoDanId", h.getId()); nk.put("hoTen", "Người ghi sớm"); nk.put("ngaySinh", "1990-01-01"); nk.put("gioiTinh", "NAM");
        nk.put("quanHe", "CHU_HO"); nk.put("ngayGhiNhan", "2025-12-31");
        kiemThongBao(goi(POST("/api/v1/nhan-khau"), dangNhap("bqt01"), nk).andExpect(status().is4xxClientError()), "01/01/2026");

        String ghiChu = json(goi(GET("/api/v1/thong-ke/dong-gop"), dangNhap("thu01"), null).andExpect(status().isOk())).get("ghiChuMauSo").asText();
        assertThat(ghiChu).contains(DinhDang.ngay(LocalDate.now())).doesNotContain(LocalDate.now().toString());
    }

    private void kiemThongBao(org.springframework.test.web.servlet.ResultActions kq, String ngayVn) throws Exception {
        var o = json(kq);
        String tb = o.get("thong_bao").asText() + " " + o.path("loi_truong");
        assertThat(tb).contains(ngayVn).doesNotContainPattern("\\d{4}-\\d{2}-\\d{2}").doesNotContainPattern("\\((QD|AC|MH|GUI)-");
    }
}
