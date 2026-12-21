package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-018 Thống kê phí bắt buộc – AC-018A…C (Sprint 4, Part-03 Hoàng Phúc Bảo). */
class US018ThongKePhiBatBuocTest extends KiemThuThuPhiCoSo {

    /** 2 hộ × 80 m² × (5.000 + 7.000) = 2 × 960.000 = 1.920.000; thu đủ 1 hộ = 960.000 (số đối chứng AC-018A). */
    private HoDan[] chuanBi() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD801", "C-801", "80.00");
        HoDan b = hoDienTich("HD802", "C-802", "80.00");
        duThao();
        phatHanh();
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(bangKeCua(a), 960000, ma())).andExpect(status().isCreated());
        return new HoDan[]{a, b};
    }

    @Test
    @DisplayName("AC-018A: phải thu 1.920.000, đã thu 960.000, còn thiếu 960.000, tỷ lệ 50%; theo loại phí khớp")
    void ac018a_soLieu() throws Exception {
        chuanBi();
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang), dangNhap("xemphi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phaiThu").value(1920000))
                .andExpect(jsonPath("$.daThu").value(960000))
                .andExpect(jsonPath("$.conThieu").value(960000))
                .andExpect(jsonPath("$.tyLeTheoTien").value(50.00))
                .andExpect(jsonPath("$.soHoPhatHanh").value(2))
                .andExpect(jsonPath("$.soHoDaNop").value(1))
                .andExpect(jsonPath("$.soHoChuaNop").value(1))
                .andExpect(jsonPath("$.theoLoaiPhi.length()").value(2))
                .andExpect(jsonPath("$.theoLoaiPhi[0].phaiThu").value(800000))
                .andExpect(jsonPath("$.theoLoaiPhi[0].daThu").value(400000))
                .andExpect(jsonPath("$.chiTiet[0].maHo").value("HD801"))
                .andExpect(jsonPath("$.chiTiet[0].trangThai").value("DA_NOP"))
                .andExpect(jsonPath("$.chiTiet[1].trangThai").value("CHUA_NOP"));
    }

    @Test
    @DisplayName("AC-018A (mốc T): chốt trước ngày phát hành → không tính bảng kê/giao dịch sau T; tỷ lệ Không áp dụng (AC-018C)")
    void ac018a_chiLayDenT() throws Exception {
        chuanBi();
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang + "&ngayChot=" + LocalDate.now().minusDays(1)), dangNhap("xemphi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phaiThu").value(0))
                .andExpect(jsonPath("$.daThu").value(0))
                .andExpect(jsonPath("$.tyLeTheoTien").doesNotExist())
                .andExpect(jsonPath("$.ghiChuTyLe").value(org.hamcrest.Matchers.startsWith("Không áp dụng")))
                .andExpect(jsonPath("$.soHoPhatHanh").value(0));
    }

    @Test
    @DisplayName("AC-018B: đúng ngày hạn nộp D chưa quá hạn; từ D+1 quá hạn 1 ngày; hộ đã nộp không vào danh sách nợ")
    void ac018b_bienThoiGian() throws Exception {
        chuanBi();
        LocalDate hanNop = LocalDate.now().plusDays(10);
        String t = dangNhap("xemphi01");
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang + "&ngayChot=" + hanNop), t, null)
                .andExpect(jsonPath("$.soHoQuaHan").value(0))
                .andExpect(jsonPath("$.hoQuaHan.length()").value(0));
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang + "&ngayChot=" + hanNop.plusDays(1)), t, null)
                .andExpect(jsonPath("$.soHoQuaHan").value(1))
                .andExpect(jsonPath("$.hoQuaHan.length()").value(1))
                .andExpect(jsonPath("$.hoQuaHan[0].maHo").value("HD802"))
                .andExpect(jsonPath("$.hoQuaHan[0].soNgayQuaHan").value(1))
                .andExpect(jsonPath("$.hoQuaHan[0].conThieu").value(960000));
    }

    @Test
    @DisplayName("AC-018C: kỳ chưa phát hành → tổng 0, tỷ lệ Không áp dụng; tham số sai/thiếu quyền bị từ chối")
    void ac018c_khongChiaChoKhong() throws Exception {
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=2030-01"), dangNhap("xemphi01"), null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.phaiThu").value(0))
                .andExpect(jsonPath("$.tyLeTheoTien").doesNotExist());
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=2030-13"), dangNhap("xemphi01"), null).andExpect(status().isBadRequest());
        goi(GET("/api/v1/thong-ke/phi-bat-buoc"), dangNhap("xemphi01"), null).andExpect(status().isBadRequest());
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang), dangNhap("bqt01"), null).andExpect(status().isForbidden());
        goi(GET("/api/v1/thong-ke/phi-bat-buoc?thang=" + thang), null, null).andExpect(status().isUnauthorized());
    }
}
