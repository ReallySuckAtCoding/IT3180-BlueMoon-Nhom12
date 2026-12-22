package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-020 Xuất báo cáo thu phí – AC-020A…C (Sprint 4, Part-04 Hoàng Việt Anh). */
class US020XuatBaoCaoThuPhiTest extends KiemThuThuPhiCoSo {

    private void chuanBi() throws Exception {
        haiLoaiPhiMau();
        HoDan a = hoDienTich("HD851", "C-851", "80.00");
        hoDienTich("HD852", "C-852", "80.00");
        duThao();
        phatHanh();
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(bangKeCua(a), 960000, ma())).andExpect(status().isCreated());
    }

    private List<String> xuat(String url, String ten) throws Exception {
        MockHttpServletResponse r = goi(GET(url), dangNhap(ten), null)
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", org.hamcrest.Matchers.containsString(".xlsx")))
                .andReturn().getResponse();
        assertThat(r.getContentType()).contains("spreadsheetml");
        return S4XuatXlsxTest.docO(r.getContentAsByteArray());
    }

    @Test
    @DisplayName("AC-020A: XLSX có bộ lọc kỳ, thời điểm chốt và xuất; tổng khớp màn hình MH-09 (1.920.000 / 960.000)")
    void ac020a_khopManHinh() throws Exception {
        chuanBi();
        List<String> o = xuat("/api/v1/bao-cao/thu-phi/phi-bat-buoc/xuat?thang=" + thang, "xemphi01");
        assertThat(o).contains("Kỳ", thang, "Thời điểm chốt (T)", "Thời điểm xuất", "xemphi01",
                "1,920,000", "960,000", "50", "HD851", "HD852", "Đã nộp", "Chưa nộp");
        List<String> tc = xuat("/api/v1/bao-cao/thu-phi/tra-cuu/xuat?tuKhoa=HD851", "xemphi01");
        assertThat(tc).contains("Từ khóa hộ", "HD851", "960,000").doesNotContain("HD852");
        assertThat(nhatKyRepo.findAll()).filteredOn(n -> n.getHanhDong().equals("XUAT_BAO_CAO")).hasSize(2);
    }

    @Test
    @DisplayName("AC-020B: bộ lọc không có dữ liệu → XLSX chỉ có tiêu đề, bộ lọc và 'Không có dữ liệu'")
    void ac020b_rong() throws Exception {
        chuanBi();
        List<String> o = xuat("/api/v1/bao-cao/thu-phi/phi-bat-buoc/xuat?thang=2030-01", "xemphi01");
        assertThat(o).contains("2030-01", "Không có dữ liệu").noneMatch(s -> s.startsWith("HD85"));
        List<String> tc = xuat("/api/v1/bao-cao/thu-phi/tra-cuu/xuat?tuKhoa=KHONG-CO", "xemphi01");
        assertThat(tc).contains("KHONG-CO", "Không có dữ liệu").noneMatch(s -> s.startsWith("HD85"));
        List<String> dg = xuat("/api/v1/bao-cao/thu-phi/dong-gop/xuat", "xemphi01");
        assertThat(dg).contains("Tất cả đợt", "Không có dữ liệu");
    }

    @Test
    @DisplayName("AC-020C: thiếu quyền/tham số sai → lỗi JSON, không có file, không ghi nhật ký xuất")
    void ac020c_khongFileTraiQuyen() throws Exception {
        chuanBi();
        goi(GET("/api/v1/bao-cao/thu-phi/phi-bat-buoc/xuat?thang=" + thang), dangNhap("bqt01"), null)
                .andExpect(status().isForbidden()).andExpect(header().doesNotExist("Content-Disposition"));
        goi(GET("/api/v1/bao-cao/thu-phi/tra-cuu/xuat"), null, null).andExpect(status().isUnauthorized());
        goi(GET("/api/v1/bao-cao/thu-phi/phi-bat-buoc/xuat?thang=2026-99"), dangNhap("xemphi01"), null)
                .andExpect(status().isBadRequest()).andExpect(header().doesNotExist("Content-Disposition"));
        goi(GET("/api/v1/bao-cao/thu-phi/dong-gop/xuat?dotId=999999"), dangNhap("xemphi01"), null)
                .andExpect(status().isNotFound()).andExpect(header().doesNotExist("Content-Disposition"));
        assertThat(nhatKyRepo.findAll()).noneMatch(n -> n.getHanhDong().equals("XUAT_BAO_CAO"));
    }
}
