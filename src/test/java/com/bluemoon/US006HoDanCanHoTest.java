package com.bluemoon;

import com.bluemoon.model.TrangThaiHieuLuc;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("BM-US-006 Quản lý hộ và căn hộ")
class US006HoDanCanHoTest extends KiemThuCoSo {

    @Test
    @DisplayName("AC-006A: thêm căn (diện tích > 0) và hộ (chủ hộ, mã căn); tra cứu lại được; mã hộ ≠ mã căn")
    void ac006A() throws Exception {
        String t = dangNhap("bqt01");
        var can = json(goi(POST("/api/v1/can-ho"), t, Map.of("maCanHo", "c-201", "toaNha", "Tòa C", "tang", 2, "dienTich", 72.5, "ngayHieuLuc", "2026-01-01"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.maCanHo").value("C-201")));
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "hd100", "tenChuHo", "Lê Văn Cường", "soDienThoai", "0912000100",
                        "canHoId", can.get("id").asLong(), "ngayBatDau", "2026-02-01"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.maHo").value("HD100"))
                .andExpect(jsonPath("$.maCanHo").value("C-201"))
                .andExpect(jsonPath("$.dienTichHienTai").value(72.5));
        goi(GET("/api/v1/ho-dan?tuKhoa=hd100"), t, null).andExpect(jsonPath("$.items[0].maHo").value("HD100"));
        goi(GET("/api/v1/ho-dan?tuKhoa=C-201"), t, null).andExpect(jsonPath("$.tongSo").value(1));
        goi(GET("/api/v1/ho-dan?tuKhoa=Cường"), t, null).andExpect(jsonPath("$.items[0].tenChuHo").value("Lê Văn Cường"));
    }

    @Test
    @DisplayName("AC-006B: trùng mã hộ/mã căn, diện tích không dương, căn đã có hộ hiện hành → báo lỗi, không tạo trùng")
    void ac006B() throws Exception {
        String t = dangNhap("bqt01");
        var c = taoCanHo("A-101", "65.50");
        var c2 = taoCanHo("A-102", "58.00");
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD001", "tenChuHo", "A", "canHoId", c.getId(), "ngayBatDau", "2026-01-01")).andExpect(status().isCreated());
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "hd001", "tenChuHo", "B", "canHoId", c2.getId(), "ngayBatDau", "2026-01-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("MA_HO_DA_TON_TAI")).andExpect(jsonPath("$.loi_truong.maHo").exists());
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD002", "tenChuHo", "B", "canHoId", c.getId(), "ngayBatDau", "2026-01-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("CAN_HO_DA_CO_HO"));
        goi(POST("/api/v1/can-ho"), t, Map.of("maCanHo", "a-101", "toaNha", "A", "tang", 1, "dienTich", 60, "ngayHieuLuc", "2026-01-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("MA_CAN_HO_DA_TON_TAI"));
        goi(POST("/api/v1/can-ho"), t, Map.of("maCanHo", "A-999", "toaNha", "A", "tang", 1, "dienTich", 0, "ngayHieuLuc", "2026-01-01"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.dienTich").exists());
        goi(POST("/api/v1/can-ho"), t, Map.of("maCanHo", "A-998", "toaNha", "A", "tang", 1, "dienTich", -5, "ngayHieuLuc", "2026-01-01"))
                .andExpect(status().isBadRequest());
        assertThat(hoDanRepo.count()).isEqualTo(1);
        assertThat(canHoRepo.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("AC-006C: cập nhật diện tích cho kỳ sau có ngày hiệu lực; phiên bản cũ giữ nguyên để tra cứu")
    void ac006C() throws Exception {
        String t = dangNhap("bqt01");
        var c = taoCanHo("A-101", "65.50");
        LocalDate ngayMoi = LocalDate.now().plusMonths(1).withDayOfMonth(1);
        goi(POST("/api/v1/can-ho/" + c.getId() + "/dien-tich"), t, Map.of("dienTich", 66.2, "ngayHieuLuc", ngayMoi.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dienTichHienTai").value(65.5)) // kỳ hiện tại không đổi
                .andExpect(jsonPath("$.lichSuDienTich.length()").value(2))
                .andExpect(jsonPath("$.lichSuDienTich[0].dienTich").value(66.2))
                .andExpect(jsonPath("$.lichSuDienTich[1].denNgay").value(ngayMoi.toString()));
        goi(POST("/api/v1/can-ho/" + c.getId() + "/dien-tich"), t, Map.of("dienTich", 70, "ngayHieuLuc", "2025-01-01"))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("NGAY_HIEU_LUC_KHONG_HOP_LE"));
        goi(POST("/api/v1/can-ho/" + c.getId() + "/dien-tich"), t, Map.of("dienTich", 0, "ngayHieuLuc", "2027-06-01"))
                .andExpect(status().isBadRequest());
        assertThat(dienTichRepo.findByCanHoIdOrderByTuNgayDesc(c.getId())).hasSize(2);
    }

    @Test
    @DisplayName("AC-006D: yêu cầu xóa hộ bị từ chối; ngừng hiệu lực giữ hồ sơ và nhật ký, căn được giải phóng")
    void ac006D() throws Exception {
        String t = dangNhap("bqt01");
        var c = taoCanHo("A-101", "65.50");
        long hoId = json(goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD001", "tenChuHo", "A", "canHoId", c.getId(), "ngayBatDau", "2026-01-01")))
                .get("id").asLong();
        goi(DELETE("/api/v1/ho-dan/" + hoId), t, null)
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("KHONG_XOA_VAT_LY"));
        goi(PUT("/api/v1/ho-dan/" + hoId + "/ngung-hieu-luc"), t, Map.of("ngayNgung", "2025-12-01", "lyDo", "x"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.ngayNgung").exists());
        goi(PUT("/api/v1/ho-dan/" + hoId + "/ngung-hieu-luc"), t, Map.of("ngayNgung", "2026-12-01", "lyDo", "Chuyển đi"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.trangThai").value("NGUNG"))
                .andExpect(jsonPath("$.nhatKy.length()").value(2));
        assertThat(hoDanRepo.findById(hoId)).get().extracting("trangThai").isEqualTo(TrangThaiHieuLuc.NGUNG);
        // căn được giải phóng cho hộ mới; hộ cũ vẫn tra cứu được
        goi(POST("/api/v1/ho-dan"), t, Map.of("maHo", "HD002", "tenChuHo", "B", "canHoId", c.getId(), "ngayBatDau", "2026-12-01"))
                .andExpect(status().isCreated());
        goi(GET("/api/v1/ho-dan?trangThai=NGUNG"), t, null).andExpect(jsonPath("$.items[0].maHo").value("HD001"));
        goi(PUT("/api/v1/ho-dan/" + hoId), t, Map.of("tenChuHo", "Sửa hộ đã ngừng")).andExpect(status().isConflict());
    }

    @Test
    @DisplayName("Phân trang và tham số sai: size > 100 bị 400")
    void phanTrang() throws Exception {
        String t = dangNhap("bqt01");
        goi(GET("/api/v1/ho-dan?size=101"), t, null).andExpect(status().isBadRequest());
        goi(GET("/api/v1/can-ho?page=-1"), t, null).andExpect(status().isBadRequest());
    }
}
