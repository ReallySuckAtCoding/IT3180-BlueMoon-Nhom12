package com.bluemoon;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiTaiKhoan;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-001 Đăng ký và duyệt tài khoản")
class US001DangKyDuyetTest extends KiemThuCoSo {

    private Map<String, Object> dangKy(String ten) {
        return Map.of("tenDangNhap", ten, "hoTen", "Nguyễn Văn Mới", "soDienThoai", "0912345678",
                "email", "moi@vidu.vn", "matKhau", "matkhau dai 2026", "xacNhanMatKhau", "matkhau dai 2026");
    }

    @Test
    @DisplayName("AC-001A: đăng ký hợp lệ tạo tài khoản Chờ duyệt, mật khẩu được băm, chưa có quyền")
    void ac001A() throws Exception {
        goi(POST("/api/v1/tai-khoan/dang-ky"), null, dangKy("Nguyen.Moi"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tenDangNhap").value("nguyen.moi"))
                .andExpect(jsonPath("$.trangThai").value("CHO_DUYET"))
                .andExpect(jsonPath("$.vaiTro").isEmpty())
                .andExpect(jsonPath("$.danhSachQuyen").isEmpty())
                .andExpect(jsonPath("$.matKhau").doesNotExist());
        NguoiDung n = nguoiDungRepo.findByTenDangNhap("nguyen.moi").orElseThrow();
        assertThat(n.getMatKhau()).startsWith("$2").isNotEqualTo("matkhau dai 2026");
        assertThat(encoder.matches("matkhau dai 2026", n.getMatKhau())).isTrue();
    }

    @Test
    @DisplayName("AC-001B: trùng tên đăng nhập hoặc thiếu trường bắt buộc bị báo lỗi theo trường, không tạo tài khoản thứ hai")
    void ac001B() throws Exception {
        long truoc = nguoiDungRepo.count();
        goi(POST("/api/v1/tai-khoan/dang-ky"), null, dangKy("BQT01"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("TEN_DANG_NHAP_DA_TON_TAI"))
                .andExpect(jsonPath("$.loi_truong.tenDangNhap").exists());
        goi(POST("/api/v1/tai-khoan/dang-ky"), null, Map.of("tenDangNhap", "", "hoTen", "", "matKhau", "x", "xacNhanMatKhau", "x"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.ma_loi").value("DU_LIEU_KHONG_HOP_LE"))
                .andExpect(jsonPath("$.loi_truong.tenDangNhap").exists())
                .andExpect(jsonPath("$.loi_truong.hoTen").exists());
        goi(POST("/api/v1/tai-khoan/dang-ky"), null, Map.of("tenDangNhap", "ngan.mk", "hoTen", "A", "matKhau", "ngan", "xacNhanMatKhau", "ngan"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.matKhau").exists());
        assertThat(nguoiDungRepo.count()).isEqualTo(truoc);
    }

    @Test
    @DisplayName("AC-001C: quản trị duyệt, chọn vai trò hợp lệ; ghi người duyệt, thời điểm, quyền đã cấp")
    void ac001C() throws Exception {
        String admin = dangNhap("admin");
        Long cho = id("cho01");
        goi(PUT("/api/v1/tai-khoan/" + cho + "/duyet"), admin, Map.of("vaiTro", "THANH_VIEN_BQT", "danhSachQuyen", List.of("HO_DAN_XEM")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("HOAT_DONG"))
                .andExpect(jsonPath("$.vaiTro").value("THANH_VIEN_BQT"))
                .andExpect(jsonPath("$.danhSachQuyen[0]").value("HO_DAN_XEM"))
                .andExpect(jsonPath("$.nguoiDuyetId").value(id("admin")))
                .andExpect(jsonPath("$.thoiDiemDuyet").isNotEmpty());
        assertThat(nhatKyRepo.findByDoiTuongAndDoiTuongIdOrderByThoiGianDescIdDesc("NGUOI_DUNG", cho))
                .anyMatch(n -> n.getHanhDong().equals("DUYET_TAI_KHOAN"));
        dangNhap("cho01"); // sau duyệt đăng nhập được
        // duyệt lại một yêu cầu đã xử lý bị chặn
        goi(PUT("/api/v1/tai-khoan/" + cho + "/duyet"), admin, Map.of("vaiTro", "QUAN_TRI"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("TRANG_THAI_KHONG_HOP_LE"));
    }

    @Test
    @DisplayName("AC-001D: tài khoản Chờ duyệt hoặc Từ chối không có phiên nghiệp vụ, không nhận dữ liệu cư dân")
    void ac001D() throws Exception {
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "cho01", "matKhau", MK))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.ma_loi").value("TAI_KHOAN_CHO_DUYET"))
                .andExpect(jsonPath("$.token").doesNotExist());
        goi(POST("/api/v1/auth/dang-nhap"), null, Map.of("tenDangNhap", "tuchoi01", "matKhau", MK))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.ma_loi").value("TAI_KHOAN_BI_TU_CHOI"))
                .andExpect(jsonPath("$.token").doesNotExist());
        goi(GET("/api/v1/ho-dan"), null, null).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("AC-001E: người không có quyền duyệt gọi trực tiếp API duyệt/sửa vai trò bị từ chối; đăng ký kèm vaiTro bị từ chối")
    void ac001E() throws Exception {
        String bqt = dangNhap("bqt01");
        Long cho = id("cho01");
        goi(PUT("/api/v1/tai-khoan/" + cho + "/duyet"), bqt, Map.of("vaiTro", "QUAN_TRI"))
                .andExpect(status().isForbidden()).andExpect(jsonPath("$.ma_loi").value("KHONG_CO_QUYEN"));
        goi(PUT("/api/v1/tai-khoan/" + id("xem01") + "/vai-tro"), bqt, Map.of("vaiTro", "QUAN_TRI"))
                .andExpect(status().isForbidden());
        goi(PUT("/api/v1/tai-khoan/" + cho + "/duyet"), null, Map.of("vaiTro", "QUAN_TRI"))
                .andExpect(status().isUnauthorized());
        assertThat(nguoiDungRepo.findById(cho).orElseThrow().getTrangThai()).isEqualTo(TrangThaiTaiKhoan.CHO_DUYET);
        // gửi kèm trường vaiTro khi đăng ký
        String body = "{\"tenDangNhap\":\"hacker01\",\"hoTen\":\"X\",\"matKhau\":\"matkhau dai 2026\",\"xacNhanMatKhau\":\"matkhau dai 2026\",\"vaiTro\":\"QUAN_TRI\"}";
        goi(POST("/api/v1/tai-khoan/dang-ky"), null, body)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.ma_loi").value("TRUONG_KHONG_DUOC_PHEP"));
        assertThat(nguoiDungRepo.existsByTenDangNhap("hacker01")).isFalse();
    }

    @Test
    @DisplayName("AC-001F: quản trị từ chối có lý do; lưu Từ chối, lịch sử, không cấp quyền")
    void ac001F() throws Exception {
        String admin = dangNhap("admin");
        Long cho = id("cho01");
        goi(PUT("/api/v1/tai-khoan/" + cho + "/tu-choi"), admin, Map.of("lyDo", ""))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.lyDo").exists());
        goi(PUT("/api/v1/tai-khoan/" + cho + "/tu-choi"), admin, Map.of("lyDo", "Không thuộc BQT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("TU_CHOI"))
                .andExpect(jsonPath("$.lyDoTuChoi").value("Không thuộc BQT"))
                .andExpect(jsonPath("$.vaiTro").isEmpty())
                .andExpect(jsonPath("$.danhSachQuyen").isEmpty());
        assertThat(nhatKyRepo.findByDoiTuongAndDoiTuongIdOrderByThoiGianDescIdDesc("NGUOI_DUNG", cho))
                .anyMatch(n -> n.getHanhDong().equals("TU_CHOI_TAI_KHOAN"));
    }
}
