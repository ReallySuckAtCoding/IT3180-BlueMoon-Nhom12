package com.bluemoon;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-005 Phân quyền")
class US005PhanQuyenTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-005A: quản trị đổi vai trò → lưu quyền mới, ghi nhật ký, hủy phiên cũ của tài khoản đích")
    void ac005A() throws Exception {
        String admin = dangNhap("admin");
        String xemCu = dangNhap("xem01");
        goi(PUT("/api/v1/tai-khoan/" + id("xem01") + "/vai-tro"), admin,
                Map.of("vaiTro", "THANH_VIEN_BQT", "danhSachQuyen", List.of("HO_DAN_SUA")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.danhSachQuyen.length()").value(2));
        goi(GET("/api/v1/ho-dan"), xemCu, null)
                .andExpect(status().isUnauthorized()).andExpect(jsonPath("$.ma_loi").value("PHIEN_HET_HAN"));
        String xemMoi = dangNhap("xem01");
        goi(POST("/api/v1/can-ho"), xemMoi, Map.of("maCanHo", "Z-101", "toaNha", "Z", "tang", 1, "dienTich", 50, "ngayHieuLuc", "2026-12-01"))
                .andExpect(status().isCreated());
        assertThat(nhatKyRepo.findByDoiTuongAndDoiTuongIdOrderByThoiGianDescIdDesc("NGUOI_DUNG", id("xem01")))
                .anyMatch(n -> n.getHanhDong().equals("DOI_VAI_TRO") && n.getNguoiThucHienId().equals(id("admin")));
        // quản trị không tự hạ quyền mình
        goi(PUT("/api/v1/tai-khoan/" + id("admin") + "/vai-tro"), admin, Map.of("vaiTro", "THANH_VIEN_BQT", "danhSachQuyen", List.of("HO_DAN_XEM")))
                .andExpect(status().isConflict());
        // khóa tài khoản cũng hủy phiên (QD-04)
        String bqt = dangNhap("bqt01");
        goi(PUT("/api/v1/tai-khoan/" + id("bqt01") + "/khoa"), admin, null).andExpect(status().isOk());
        goi(GET("/api/v1/ho-dan"), bqt, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC-005B (phần Sprint 1): tài khoản không có quyền gọi trực tiếp API ngoài quyền bị từ chối 403")
    void ac005B() throws Exception {
        // Chưa có API ghi thu ở Sprint 1; kiểm tra cùng cơ chế trên các API quản trị
        String bqt = dangNhap("bqt01");
        goi(GET("/api/v1/tai-khoan"), bqt, null).andExpect(status().isForbidden());
        goi(PUT("/api/v1/tai-khoan/" + id("khoa01") + "/mo-khoa"), bqt, null).andExpect(status().isForbidden());
        var tk = nguoiDungRepo.findByTenDangNhap("bqt01").orElseThrow();
        var khongQuyen = taoNguoiDung("rong01", com.bluemoon.model.VaiTro.THANH_VIEN_BQT,
                com.bluemoon.model.TrangThaiTaiKhoan.HOAT_DONG, java.util.Set.of());
        String t = dangNhap(khongQuyen.getTenDangNhap());
        goi(GET("/api/v1/ho-dan"), t, null).andExpect(status().isForbidden());
        goi(GET("/api/v1/can-ho"), t, null).andExpect(status().isForbidden());
        assertThat(tk.getId()).isNotNull();
    }

    @Test
    @DisplayName("AC-005C: tài khoản chỉ xem gửi thêm/sửa/xóa bị 403, dữ liệu giữ nguyên")
    void ac005C() throws Exception {
        var c = taoCanHo("A-101", "65.50");
        String bqt = dangNhap("bqt01");
        var ho = json(goi(POST("/api/v1/ho-dan"), bqt, Map.of("maHo", "HD001", "tenChuHo", "Nguyễn Văn An", "canHoId", c.getId(), "ngayBatDau", "2026-01-01")));
        long hoId = ho.get("id").asLong();
        String xem = dangNhap("xem01");
        goi(GET("/api/v1/ho-dan"), xem, null).andExpect(status().isOk());
        goi(POST("/api/v1/ho-dan"), xem, Map.of("maHo", "HD002", "tenChuHo", "B", "canHoId", c.getId(), "ngayBatDau", "2026-01-01"))
                .andExpect(status().isForbidden());
        goi(PUT("/api/v1/ho-dan/" + hoId), xem, Map.of("tenChuHo", "Đổi tên")).andExpect(status().isForbidden());
        goi(PUT("/api/v1/ho-dan/" + hoId + "/ngung-hieu-luc"), xem, Map.of("ngayNgung", "2026-12-01", "lyDo", "x")).andExpect(status().isForbidden());
        goi(DELETE("/api/v1/ho-dan/" + hoId), xem, null).andExpect(status().isForbidden());
        goi(POST("/api/v1/can-ho"), xem, Map.of("maCanHo", "Z-1", "toaNha", "Z", "tang", 1, "dienTich", 50, "ngayHieuLuc", "2026-12-01")).andExpect(status().isForbidden());
        goi(POST("/api/v1/can-ho/" + c.getId() + "/dien-tich"), xem, Map.of("dienTich", 70, "ngayHieuLuc", "2027-01-01")).andExpect(status().isForbidden());
        var sau = hoDanRepo.findById(hoId).orElseThrow();
        assertThat(sau.getTenChuHo()).isEqualTo("Nguyễn Văn An");
        assertThat(hoDanRepo.count()).isEqualTo(1);
        assertThat(dienTichRepo.findByCanHoIdOrderByTuNgayDesc(c.getId())).hasSize(1);
    }
}
