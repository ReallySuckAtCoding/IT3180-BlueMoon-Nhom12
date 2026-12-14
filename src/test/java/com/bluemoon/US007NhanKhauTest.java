package com.bluemoon;

import com.bluemoon.model.HoDan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-007 Quản lý nhân khẩu – AC-007A…C (S2-04, S2-06). */
class US007NhanKhauTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-007A: thêm nhân khẩu đủ trường vào hộ → lưu liên kết hộ và hiện trong danh sách")
    void ac007a_themVaHienTrongDanhSach() throws Exception {
        HoDan h = taoHo("HD101", "C-101");
        String t = dangNhap("bqt01");
        long id = themNhanKhau(t, h.getId(), "Nguyễn Văn Bố", "001090000001", "CHU_HO", "2026-01-01");
        goi(GET("/api/v1/nhan-khau/" + id), t, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.maNhanKhau").value(String.format("NK%05d", id)))
                .andExpect(jsonPath("$.maHo").value("HD101"))
                .andExpect(jsonPath("$.quanHe").value("CHU_HO"))
                .andExpect(jsonPath("$.trangThaiCuTru").value("DANG_CU_TRU"));
        goi(GET("/api/v1/nhan-khau?hoDanId=" + h.getId()), t, null)
                .andExpect(jsonPath("$.tongSo").value(1)).andExpect(jsonPath("$.items[0].hoTen").value("Nguyễn Văn Bố"));
        goi(GET("/api/v1/ho-dan/" + h.getId() + "/nhan-khau"), t, null)
                .andExpect(jsonPath("$.thanhVien.length()").value(1));
        // Tài khoản chỉ xem được tra cứu nhưng không được thêm (AC-NFR-001A)
        String xem = dangNhap("xem01");
        goi(GET("/api/v1/nhan-khau?tuKhoa=Bố"), xem, null).andExpect(status().isOk()).andExpect(jsonPath("$.tongSo").value(1));
        Map<String, Object> b = mau(h.getId());
        goi(POST("/api/v1/nhan-khau"), xem, b).andExpect(status().isForbidden());
        assertThat(nhanKhauRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC-007B: thiếu trường bắt buộc hoặc trùng CCCD → báo lỗi, không tạo bản ghi")
    void ac007b_thieuTruongHoacTrung() throws Exception {
        HoDan h = taoHo("HD102", "C-102");
        String t = dangNhap("bqt01");
        themNhanKhau(t, h.getId(), "Người Một", "001090000002", "CHU_HO", "2026-01-01");

        Map<String, Object> thieu = mau(h.getId());
        thieu.remove("hoTen");
        goi(POST("/api/v1/nhan-khau"), t, thieu).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.hoTen").exists());

        Map<String, Object> trung = mau(h.getId());
        trung.put("soDinhDanh", "001090000002");
        goi(POST("/api/v1/nhan-khau"), t, trung).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("DINH_DANH_DA_TON_TAI"))
                .andExpect(jsonPath("$.loi_truong.soDinhDanh").exists());

        Map<String, Object> ngaySai = mau(h.getId());
        ngaySai.put("ngaySinh", "2026-06-01");
        ngaySai.put("ngayGhiNhan", "2026-05-01");
        goi(POST("/api/v1/nhan-khau"), t, ngaySai).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.loi_truong.ngaySinh").exists());

        Map<String, Object> haiChuHo = mau(h.getId());
        haiChuHo.put("quanHe", "CHU_HO");
        goi(POST("/api/v1/nhan-khau"), t, haiChuHo).andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("QUAN_HE_XUNG_DOT"));

        assertThat(nhanKhauRepo.count()).isEqualTo(1);
        assertThat(cuTruRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC-007C: sửa hồ sơ ghi nhật ký trước/sau, không mất lịch sử cư trú; trẻ em không cần CCCD")
    void ac007c_suaGiuLichSu() throws Exception {
        HoDan h = taoHo("HD103", "C-103");
        String t = dangNhap("bqt01");
        Map<String, Object> con = mau(h.getId());
        con.put("ngaySinh", "2020-03-01");
        con.put("soDinhDanh", "");
        long id = json(goi(POST("/api/v1/nhan-khau"), t, con).andExpect(status().isCreated())).get("id").asLong();

        Map<String, Object> sua = new HashMap<>(Map.of("hoTen", "Bé Na", "ngaySinh", "2020-03-01", "gioiTinh", "NU"));
        goi(PUT("/api/v1/nhan-khau/" + id), t, sua).andExpect(status().isOk())
                .andExpect(jsonPath("$.hoTen").value("Bé Na"))
                .andExpect(jsonPath("$.soDinhDanh").doesNotExist())
                .andExpect(jsonPath("$.lichSuCuTru.length()").value(1))
                .andExpect(jsonPath("$.lichSuCuTru[0].tuNgay").value("2026-02-01"))
                .andExpect(jsonPath("$.maHo").value("HD103"))
                .andExpect(jsonPath("$.nhatKy[0].noiDung").value(org.hamcrest.Matchers.containsString("họ tên Bé Ti → Bé Na")));
        // Sửa không cho đổi hộ/quan hệ qua form hồ sơ (trường lạ bị từ chối)
        sua.put("hoDanId", h.getId());
        goi(PUT("/api/v1/nhan-khau/" + id), t, sua).andExpect(status().isBadRequest());
        assertThat(cuTruRepo.count()).isEqualTo(1);
    }

    private Map<String, Object> mau(long hoDanId) {
        Map<String, Object> b = new HashMap<>();
        b.put("hoTen", "Bé Ti");
        b.put("ngaySinh", "2019-01-01");
        b.put("gioiTinh", "NAM");
        b.put("hoDanId", hoDanId);
        b.put("quanHe", "CON");
        b.put("ngayGhiNhan", "2026-02-01");
        return b;
    }
}
