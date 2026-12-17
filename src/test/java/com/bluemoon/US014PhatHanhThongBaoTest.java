package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-014 Phát hành thông báo thu phí – AC-014A…C (S3-12, S3-14). */
class US014PhatHanhThongBaoTest extends KiemThuThuPhiCoSo {

    private final String maThang = YearMonth.now().format(DateTimeFormatter.ofPattern("yyyyMM"));

    @Test
    @DisplayName("AC-014A: dự thảo hợp lệ + hạn nộp → mã bảng kê, dòng phải thu chính thức, lưu bản chụp giá/diện tích")
    void ac014a_phatHanh() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD901", "A-901", "80.00");
        duThao();
        String t = dangNhap("phi01");
        LocalDate han = LocalDate.now().plusDays(10);
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of("hanNop", han.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhatHanh").value(1))
                .andExpect(jsonPath("$.tongTien").value(960000))
                .andExpect(jsonPath("$.maBangKe[0]").value("BK-" + maThang + "-HD901"))
                .andExpect(jsonPath("$.thongBao").value("Đã phát hành thành công 1 thông báo thu phí kỳ "
                        + YearMonth.now().format(DateTimeFormatter.ofPattern("MM/yyyy")) + "."));
        long id = bangKeCua(h);
        goi(GET("/api/v1/bang-ke/" + id), t, null)
                .andExpect(jsonPath("$.maBangKe").value("BK-" + maThang + "-HD901"))
                .andExpect(jsonPath("$.trangThai").value("DA_PHAT_HANH"))
                .andExpect(jsonPath("$.trangThaiHienThi").value("CHUA_NOP"))
                .andExpect(jsonPath("$.hanNop").value(han.toString()))
                .andExpect(jsonPath("$.maHo").value("HD901"))
                .andExpect(jsonPath("$.dienTich").value(80.0))
                .andExpect(jsonPath("$.dong[0].donGia").value(5000.0))
                .andExpect(jsonPath("$.dong[0].bieuPhiId").isNumber())
                .andExpect(jsonPath("$.dong[1].soTien").value(560000));
        // thiếu hạn nộp / hạn nộp trong quá khứ / không có quyền
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.hanNop").value("Vui lòng chọn ngày hạn nộp tiền trước khi phát hành."));
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of("hanNop", LocalDate.now().minusDays(1).toString()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.hanNop").exists());
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), dangNhap("xemphi01"), Map.of("hanNop", han.toString()))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-014B: dự thảo còn lỗi → báo lỗi; hộ lỗi không được phát hành, hộ hợp lệ phát hành riêng (QD-08)")
    void ac014b_conLoi() throws Exception {
        haiLoaiPhiMau();
        hoThieuDienTich("HD902", "C-902");
        String t = dangNhap("phi01");
        duThao();
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of("hanNop", LocalDate.now().plusDays(5).toString()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("KHONG_CO_BANG_KE_HOP_LE"));
        assertThat(bangKeRepo.count()).isZero();

        HoDan ok = hoDienTich("HD903", "A-903", "60.00");
        duThao();
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), t, Map.of("hanNop", LocalDate.now().plusDays(5).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhatHanh").value(1))
                .andExpect(jsonPath("$.hoBiChan[0].maHo").value("HD902"));
        assertThat(bangKeRepo.count()).isEqualTo(1);
        assertThat(bangKeRepo.findById(bangKeCua(ok)).orElseThrow().getMaBangKe()).isEqualTo("BK-" + maThang + "-HD903");
        // Kỳ chưa có dự thảo
        goi(POST("/api/v1/ky-thu/" + YearMonth.now().plusMonths(1) + "/phat-hanh"), t, Map.of("hanNop", LocalDate.now().plusDays(5).toString()))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("AC-014C: thông báo đã phát hành xem/in lại → cùng mã, cùng số tiền, không tạo lần phải thu mới")
    void ac014c_inLai() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD904", "A-904", "80.00");
        duThao();
        phatHanh();
        long id = bangKeCua(h);
        String t = dangNhap("xemphi01");
        String lan1 = goi(GET("/api/v1/bang-ke/" + id), t, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String lan2 = goi(GET("/api/v1/bang-ke/" + id), t, null).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        assertThat(lan2).isEqualTo(lan1);
        assertThat(bangKeRepo.count()).isEqualTo(1);
        // Phát hành lại kỳ không tạo thêm bảng kê, không đổi mã
        goi(POST("/api/v1/ky-thu/" + thang + "/phat-hanh"), dangNhap("phi01"), Map.of("hanNop", LocalDate.now().plusDays(3).toString()))
                .andExpect(status().isConflict());
        goi(GET("/api/v1/bang-ke/" + id), t, null).andExpect(jsonPath("$.hanNop").value(LocalDate.now().plusDays(10).toString()));
        // MH-05 danh sách chỉ có bảng kê đã phát hành
        goi(GET("/api/v1/bang-ke?thang=" + thang), t, null).andExpect(jsonPath("$.tongSo").value(1))
                .andExpect(jsonPath("$.items[0].maBangKe").value("BK-" + maThang + "-HD904"));
    }
}
