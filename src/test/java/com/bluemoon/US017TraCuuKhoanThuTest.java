package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-017 Tra cứu khoản thu và lịch sử – AC-017A…C (Sprint 4, Part-02 Nguyễn Gia Bảo). */
class US017TraCuuKhoanThuTest extends KiemThuThuPhiCoSo {

    private final String thangTruoc = YearMonth.now().minusMonths(1).toString();
    private String soPhieuThuPhi;

    /** HD701 có 2 kỳ (tháng trước đã nộp, tháng này chưa) + 1 đóng góp; HD702 có 2 kỳ chưa nộp. */
    private HoDan chuanBi() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD701", "C-701", "50.00");
        hoDienTich("HD702", "C-702", "60.00");
        String phi = dangNhap("phi01"), thu = dangNhap("thu01");
        for (String th : new String[]{thangTruoc, thang}) {
            goi(POST("/api/v1/ky-thu/" + th + "/du-thao"), phi, null).andExpect(status().isOk());
            goi(POST("/api/v1/ky-thu/" + th + "/phat-hanh"), phi, Map.of("hanNop", LocalDate.now().plusDays(5).toString())).andExpect(status().isOk());
        }
        long bkTruoc = bangKeRepo.findByHoDanIdAndKy(a.getId(), YearMonth.parse(thangTruoc).atDay(1)).orElseThrow().getId();
        soPhieuThuPhi = json(goi(POST("/api/v1/thu-phi"), thu, thu(bkTruoc, 600000, ma())).andExpect(status().isCreated())).get("soPhieu").asText();
        long dot = json(goi(POST("/api/v1/dot-dong-gop"), phi, Map.of("ten", "Quỹ khuyến học", "mucDich", "Thử", "tuNgay", LocalDate.now().toString(),
                "denNgay", LocalDate.now().plusDays(5).toString())).andExpect(status().isCreated())).get("id").asLong();
        Map<String, Object> g = new HashMap<>();
        g.put("dotDongGopId", dot); g.put("hoDanId", a.getId()); g.put("soTien", 200000); g.put("hinhThuc", "TIEN_MAT"); g.put("maThaoTac", ma());
        goi(POST("/api/v1/dong-gop"), thu, g).andExpect(status().isCreated());
        return a;
    }

    @Test
    @DisplayName("AC-017A: lọc theo hộ thấy cả bắt buộc và tự nguyện, phân biệt loại; lọc kỳ chỉ còn khoản của kỳ")
    void ac017a_loc() throws Exception {
        chuanBi();
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=HD701"), t, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(3))
                .andExpect(jsonPath("$.items[?(@.loai=='TU_NGUYEN')].daThu").value(200000))
                .andExpect(jsonPath("$.items[?(@.loai=='TU_NGUYEN')].conThieu").value(org.hamcrest.Matchers.contains((Object) null)))
                .andExpect(jsonPath("$.tongPhaiThu").value(1200000))
                .andExpect(jsonPath("$.tongDaThu").value(600000))
                .andExpect(jsonPath("$.tongTuNguyen").value(200000));
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=HD701&thang=" + thangTruoc), t, null)
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.items[0].loai").value("BAT_BUOC"))
                .andExpect(jsonPath("$.items[0].ky").value(thangTruoc))
                .andExpect(jsonPath("$.items[0].trangThai").value("DA_NOP"))
                .andExpect(jsonPath("$.items[0].soPhieu").value(soPhieuThuPhi));
        // Lọc kỳ cho mọi hộ: 2 hộ, không có dòng tự nguyện
        goi(GET("/api/v1/tra-cuu/khoan-thu?thang=" + thang), t, null)
                .andExpect(jsonPath("$.tongSo").value(2))
                .andExpect(jsonPath("$.items[?(@.loai=='TU_NGUYEN')]").isEmpty());
        // Lọc loại tự nguyện
        goi(GET("/api/v1/tra-cuu/khoan-thu?loai=TU_NGUYEN"), t, null)
                .andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.items[0].maDot").exists());
        // Lọc loại phí: chỉ số tiền dòng phí dịch vụ (50 m² × 5.000)
        long phiDv = loaiPhiRepo.findAll().stream().filter(l -> l.getMa().equals("PHI_DICH_VU")).findFirst().orElseThrow().getId();
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=HD701&thang=" + thang + "&loaiPhiId=" + phiDv), t, null)
                .andExpect(jsonPath("$.items[0].phaiThu").value(250000))
                .andExpect(jsonPath("$.items[0].noiDung").value(org.hamcrest.Matchers.startsWith("Phí dịch vụ")));
    }

    @Test
    @DisplayName("AC-017B: không có kết quả → danh sách rỗng + thông báo, không lẫn số liệu hộ khác; tham số sai 400")
    void ac017b_khongCoKetQua() throws Exception {
        chuanBi();
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=KHONG-CO-HO-NAY"), t, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongSo").value(0))
                .andExpect(jsonPath("$.items.length()").value(0))
                .andExpect(jsonPath("$.tongPhaiThu").value(0))
                .andExpect(jsonPath("$.thongBao").value(org.hamcrest.Matchers.startsWith("Không tìm thấy")));
        goi(GET("/api/v1/tra-cuu/khoan-thu?tuKhoa=HD702&thang=2020-01"), t, null).andExpect(jsonPath("$.tongSo").value(0));
        goi(GET("/api/v1/tra-cuu/khoan-thu?loai=SAI"), t, null).andExpect(status().isBadRequest());
        goi(GET("/api/v1/tra-cuu/khoan-thu?thang=2026-99"), t, null).andExpect(status().isBadRequest());
        goi(GET("/api/v1/tra-cuu/khoan-thu"), dangNhap("bqt01"), null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-017C: xem/in lại phiếu từ kết quả tra cứu giữ cùng mã, số tiền; không tạo giao dịch mới")
    void ac017c_inLai() throws Exception {
        chuanBi();
        long soGd = giaoDichThuPhiRepo.count(), soPhieu = phieuThuRepo.count();
        String t = dangNhap("xemphi01");
        for (int i = 0; i < 2; i++) {
            goi(GET("/api/v1/phieu-thu/" + soPhieuThuPhi), t, null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.soPhieu").value(soPhieuThuPhi))
                    .andExpect(jsonPath("$.tongTien").value(600000));
        }
        assertThat(giaoDichThuPhiRepo.count()).isEqualTo(soGd);
        assertThat(phieuThuRepo.count()).isEqualTo(soPhieu);
    }
}
