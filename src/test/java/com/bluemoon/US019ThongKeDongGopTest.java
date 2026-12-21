package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-019 Thống kê đóng góp tự nguyện – AC-019A…C (Sprint 4, Part-03 Hoàng Phúc Bảo). */
class US019ThongKeDongGopTest extends KiemThuCoSo {

    private long taoDot(String ten) throws Exception {
        return json(goi(POST("/api/v1/dot-dong-gop"), dangNhap("phi01"),
                Map.of("ten", ten, "mucDich", "Thử thống kê", "tuNgay", LocalDate.now().toString(),
                        "denNgay", LocalDate.now().plusDays(10).toString())).andExpect(status().isCreated())).get("id").asLong();
    }

    private void gop(String t, long dot, HoDan h, long soTien) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("dotDongGopId", dot); m.put("hoDanId", h.getId()); m.put("soTien", soTien);
        m.put("hinhThuc", "TIEN_MAT"); m.put("maThaoTac", UUID.randomUUID().toString());
        goi(POST("/api/v1/dong-gop"), t, m).andExpect(status().isCreated());
    }

    @Test
    @DisplayName("AC-019A/B: tổng = tổng thực nhận; hộ đóng 2 lần đếm 1 hộ nhưng cộng đủ tiền")
    void ac019ab_tongHop() throws Exception {
        HoDan a = taoHo("HD901", "C-901"), b = taoHo("HD902", "C-902");
        taoHo("HD903", "C-903");
        long dot = taoDot("Quỹ khuyến học");
        long dotKhac = taoDot("Quỹ vì người nghèo");
        String t = dangNhap("thu01");
        gop(t, dot, a, 50000);
        gop(t, dot, a, 70000);
        gop(t, dot, b, 30000);
        gop(t, dotKhac, b, 999000);
        goi(GET("/api/v1/thong-ke/dong-gop?dotId=" + dot), dangNhap("xemphi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongTien").value(150000))
                .andExpect(jsonPath("$.soGiaoDich").value(3))
                .andExpect(jsonPath("$.soHoThamGia").value(2))
                .andExpect(jsonPath("$.hoThamGia.length()").value(2))
                .andExpect(jsonPath("$.hoThamGia[0].maHo").value("HD901"))
                .andExpect(jsonPath("$.hoThamGia[0].soLan").value(2))
                .andExpect(jsonPath("$.hoThamGia[0].tongTien").value(120000));
        // Không lọc đợt: 2 đợt, tổng tất cả
        goi(GET("/api/v1/thong-ke/dong-gop"), dangNhap("xemphi01"), null)
                .andExpect(jsonPath("$.tongTien").value(1149000))
                .andExpect(jsonPath("$.theoDot.length()").value(2))
                .andExpect(jsonPath("$.soHoThamGia").value(2));
    }

    @Test
    @DisplayName("AC-019C: hộ không tham gia không có nợ/phạt; tỷ lệ tham gia ghi rõ mẫu số; đợt không tồn tại 404; thiếu quyền 403")
    void ac019c_khongNo() throws Exception {
        HoDan a = taoHo("HD911", "C-911");
        taoHo("HD912", "C-912");
        taoHo("HD913", "C-913");
        long dot = taoDot("Quỹ trung thu");
        gop(dangNhap("thu01"), dot, a, 100000);
        goi(GET("/api/v1/thong-ke/dong-gop?dotId=" + dot), dangNhap("xemphi01"), null)
                .andExpect(jsonPath("$.soHoXet").value(3))
                .andExpect(jsonPath("$.tyLeThamGia").value(33.33))
                .andExpect(jsonPath("$.ghiChuMauSo").value(org.hamcrest.Matchers.containsString("3 hộ")))
                .andExpect(jsonPath("$.hoThamGia.length()").value(1))
                .andExpect(jsonPath("$.hoThamGia[0].conThieu").doesNotExist())
                .andExpect(jsonPath("$.conThieu").doesNotExist());
        goi(GET("/api/v1/thong-ke/dong-gop?dotId=999999"), dangNhap("xemphi01"), null).andExpect(status().isNotFound());
        goi(GET("/api/v1/thong-ke/dong-gop?dotId=" + dot), dangNhap("bqt01"), null).andExpect(status().isForbidden());
    }
}
