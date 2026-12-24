package com.bluemoon;

import com.bluemoon.model.BangKeThu;
import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 5 – Phần 04: thông báo trong ứng dụng, số liệu Trang chủ, MH-10 mở rộng. */
class S5ThongBaoTrangChuMh10Test extends KiemThuThuPhiCoSo {

    @org.springframework.beans.factory.annotation.Autowired
    com.bluemoon.service.thongbao.ThongBaoUngDungService thongBaoService;

    private long taoDot(String ten, Integer mucTieu) throws Exception {
        Map<String, Object> m = new HashMap<>();
        m.put("ten", ten); m.put("mucDich", "Thử MH-10"); m.put("tuNgay", LocalDate.now().toString());
        m.put("denNgay", LocalDate.now().plusDays(20).toString());
        if (mucTieu != null) m.put("mucTieu", mucTieu);
        return json(goi(POST("/api/v1/dot-dong-gop"), dangNhap("phi01"), m).andExpect(status().isCreated())).get("id").asLong();
    }

    private void gop(long dot, HoDan h, int soTien) throws Exception {
        goi(POST("/api/v1/dong-gop"), dangNhap("thu01"), Map.of("dotDongGopId", dot, "hoDanId", h.getId(), "soTien", soTien,
                "hinhThuc", "TIEN_MAT", "maThaoTac", ma())).andExpect(status().isCreated());
    }

    /** Đưa bảng kê về quá hạn: hạn nộp hôm qua. */
    private void quaHan(HoDan h) {
        BangKeThu b = bangKeRepo.findById(bangKeCua(h)).orElseThrow();
        b.setHanNop(LocalDate.now().minusDays(1));
        bangKeRepo.save(b);
    }

    @Test
    @DisplayName("Thông báo quá hạn phí: mỗi bảng kê quá hạn đúng 1 thông báo dù quét nhiều lần; đã nộp thì conHieuLuc=false")
    void thongBaoQuaHanKhongTrung() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD961", "G-961", "70.00");
        HoDan b = hoDienTich("HD962", "G-962", "50.00");
        duThao();
        phatHanh();
        quaHan(a);
        assertThat(thongBaoService.quetQuaHan()).isEqualTo(1);
        assertThat(thongBaoService.quetQuaHan()).isZero();
        assertThat(thongBaoService.quetQuaHan()).isZero();
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/thong-bao-ung-dung?loai=QUA_HAN_PHI"), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.items[0].tieuDe").value(org.hamcrest.Matchers.containsString("HD961")))
                .andExpect(jsonPath("$.items[0].conHieuLuc").value(true));
        assertThat(thongBaoRepo.count()).isEqualTo(1);
        // bqt01 không có KHOAN_THU_XEM → không thấy
        goi(GET("/api/v1/thong-bao-ung-dung"), dangNhap("bqt01"), null).andExpect(jsonPath("$.tongSo").value(0));
        // Thu xong → thông báo còn trong lịch sử nhưng không còn hiệu lực, quét lại không sinh thêm
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(bangKeCua(a), 840000, ma())).andExpect(status().isCreated());
        assertThat(thongBaoService.quetQuaHan()).isZero();
        goi(GET("/api/v1/thong-bao-ung-dung?loai=QUA_HAN_PHI"), t, null).andExpect(jsonPath("$.items[0].conHieuLuc").value(false));
    }

    @Test
    @DisplayName("Thông báo mở đợt mới + đánh dấu đã đọc theo từng người")
    void thongBaoDotMoi() throws Exception {
        long dot = taoDot("Quỹ trung thu", 5_000_000);
        String t = dangNhap("thu01");
        var ds = json(goi(GET("/api/v1/thong-bao-ung-dung"), t, null).andExpect(status().isOk()));
        assertThat(ds.get("soChuaDoc").asLong()).isEqualTo(1);
        assertThat(ds.get("items").get(0).get("loai").asText()).isEqualTo("DOT_DONG_GOP_MOI");
        assertThat(ds.get("items").get(0).get("lienKet").asText()).contains("dotId=" + dot);
        long id = ds.get("items").get(0).get("id").asLong();
        goi(POST("/api/v1/thong-bao-ung-dung/" + id + "/da-doc"), t, null).andExpect(status().isOk());
        goi(POST("/api/v1/thong-bao-ung-dung/" + id + "/da-doc"), t, null).andExpect(status().isOk());
        goi(GET("/api/v1/thong-bao-ung-dung"), t, null).andExpect(jsonPath("$.soChuaDoc").value(0));
        goi(GET("/api/v1/thong-bao-ung-dung"), dangNhap("phi01"), null).andExpect(jsonPath("$.soChuaDoc").value(1));
        goi(POST("/api/v1/thong-bao-ung-dung/da-doc-tat-ca"), dangNhap("phi01"), null).andExpect(status().isOk());
        goi(GET("/api/v1/thong-bao-ung-dung"), dangNhap("phi01"), null).andExpect(jsonPath("$.soChuaDoc").value(0));
    }

    @Test
    @DisplayName("Trang chủ: đã thu, còn thiếu kỳ hiện tại, số hộ quá hạn, đợt đang mở – khớp thống kê MH-09; bqt01 không thấy tài chính")
    void trangChu() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD971", "H-971", "70.00");   // 840.000 đ
        HoDan b = hoDienTich("HD972", "H-972", "50.00");   // 600.000 đ
        hoDienTich("HD973", "H-973", "60.00");             // 720.000 đ
        duThao();
        phatHanh();
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(bangKeCua(a), 840000, ma())).andExpect(status().isCreated());
        quaHan(b);
        long dot = taoDot("Quỹ vì người nghèo", 1_000_000);
        gop(dot, a, 250_000);
        goi(GET("/api/v1/trang-chu/tong-quan"), dangNhap("admin"), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.taiChinh.kyHienTai").value(thang))
                .andExpect(jsonPath("$.taiChinh.laThangHienTai").value(true))
                .andExpect(jsonPath("$.taiChinh.phaiThu").value(2160000))
                .andExpect(jsonPath("$.taiChinh.daThu").value(840000))
                .andExpect(jsonPath("$.taiChinh.conThieu").value(1320000))
                .andExpect(jsonPath("$.taiChinh.soHoQuaHan").value(1))
                .andExpect(jsonPath("$.taiChinh.dotDangMo[0].tongDaNhan").value(250000))
                .andExpect(jsonPath("$.taiChinh.dotDangMo[0].phanTramMucTieu").value(25.0));
        var tk = json(goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang), dangNhap("xemphi01"), null));
        assertThat(tk.get("daThu").asLong()).isEqualTo(840000);
        goi(GET("/api/v1/trang-chu/tong-quan"), dangNhap("bqt01"), null).andExpect(jsonPath("$.taiChinh").doesNotExist());
    }

    @Test
    @DisplayName("MH-10: mục tiêu, thực nhận, %, hộ chưa đóng góp ghi 'không phải nợ', lọc tòa/tầng/ngày, chi tiết giao dịch hộ")
    void mh10() throws Exception {
        HoDan a = hoDienTich("HD981", "K-981", "70.00");
        HoDan b = hoDienTich("HD982", "K-982", "70.00");
        com.bluemoon.model.CanHo cb = b.getCanHo();
        cb.setToaNha("Tòa B");
        cb.setTang(5);
        canHoRepo.save(cb);
        long dot = taoDot("Quỹ khuyến học MH10", 2_000_000);
        long dot2 = taoDot("Quỹ không mục tiêu", null);
        gop(dot, a, 300_000);
        gop(dot, a, 200_000);
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/thong-ke/dong-gop/mh10?dotId=" + dot), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.tongMucTieu").value(2000000))
                .andExpect(jsonPath("$.tongThucNhan").value(500000))
                .andExpect(jsonPath("$.phanTramHoanThanh").value(25.0))
                .andExpect(jsonPath("$.soHoThamGia").value(1))
                .andExpect(jsonPath("$.kieuBieuDo").value("THEO_NGAY"))
                .andExpect(jsonPath("$.theoNgay[0].soTien").value(500000))
                .andExpect(jsonPath("$.hoChuaDongGop.length()").value(1))
                .andExpect(jsonPath("$.hoChuaDongGop[0].maHo").value("HD982"))
                .andExpect(jsonPath("$.hoChuaDongGop[0].ghiChu").value(org.hamcrest.Matchers.containsString("Không phải nợ")));
        // Lọc tòa B / tầng 5: không có giao dịch → trạng thái rỗng thân thiện
        goi(GET("/api/v1/thong-ke/dong-gop/mh10?dotId=" + dot + "&toaNha=Tòa B&tang=5"), t, null)
                .andExpect(jsonPath("$.rong").value(true))
                .andExpect(jsonPath("$.thongBaoRong").value(org.hamcrest.Matchers.containsString("chưa có giao dịch")))
                .andExpect(jsonPath("$.hoChuaDongGop[0].maHo").value("HD982"));
        // Đợt chưa có giao dịch, không mục tiêu
        goi(GET("/api/v1/thong-ke/dong-gop/mh10?dotId=" + dot2), t, null)
                .andExpect(jsonPath("$.rong").value(true)).andExpect(jsonPath("$.phanTramHoanThanh").doesNotExist());
        // Tất cả đợt → so sánh đợt
        goi(GET("/api/v1/thong-ke/dong-gop/mh10"), t, null).andExpect(jsonPath("$.kieuBieuDo").value("SO_SANH_DOT"))
                .andExpect(jsonPath("$.theoDot.length()").value(2));
        // Lọc ngày ngoài khoảng → 0; đến < từ → 400
        String mai = LocalDate.now().plusDays(1).toString();
        goi(GET("/api/v1/thong-ke/dong-gop/mh10?dotId=" + dot + "&tuNgay=" + mai), t, null).andExpect(jsonPath("$.tongThucNhan").value(0));
        goi(GET("/api/v1/thong-ke/dong-gop/mh10?tuNgay=" + mai + "&denNgay=" + LocalDate.now()), t, null).andExpect(status().isBadRequest());
        // Chi tiết giao dịch của hộ, có số phiếu để in biên nhận
        goi(GET("/api/v1/thong-ke/dong-gop/ho/" + a.getId() + "?dotId=" + dot), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.giaoDich.length()").value(2))
                .andExpect(jsonPath("$.tongTien").value(500000))
                .andExpect(jsonPath("$.giaoDich[0].soPhieu").value(org.hamcrest.Matchers.startsWith("PT-")));
        goi(GET("/api/v1/thong-ke/dong-gop/mh10"), dangNhap("bqt01"), null).andExpect(status().isForbidden());
    }
}
