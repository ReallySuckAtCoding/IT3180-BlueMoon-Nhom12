package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.model.KetQuaThaoTac;
import com.bluemoon.model.NhatKyKiemToan;
import com.bluemoon.service.kiemtoan.KiemToanService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Sprint 5 – Phần 01: audit log ghi đúng người, thời điểm, loại thao tác, đối tượng, kết quả; không sửa/xóa; không lộ dữ liệu nhạy cảm. */
class S5KiemToanTest extends KiemThuThuPhiCoSo {

    private List<NhatKyKiemToan> cua(String doiTuong, Long id) {
        return kiemToanRepo.findByDoiTuongAndDoiTuongIdOrderByIdDesc(doiTuong, id);
    }

    @Test
    @DisplayName("Sửa thông tin hộ: ghi người sửa (bqt01), thời điểm, SUA_HO_DAN, mã hộ, THANH_CONG; không ghi số điện thoại")
    void suaHo() throws Exception {
        HoDan h = taoHo("HD951", "F-951");
        String t = dangNhap("bqt01");
        LocalDateTime truoc = LocalDateTime.now().minusSeconds(1);
        goi(PUT("/api/v1/ho-dan/" + h.getId()), t, Map.of("tenChuHo", "Tên mới", "soDienThoai", "0912345678")).andExpect(status().isOk());
        NhatKyKiemToan n = cua("HO_DAN", h.getId()).get(0);
        assertThat(n.getTenDangNhap()).isEqualTo("bqt01");
        assertThat(n.getNguoiThucHienId()).isEqualTo(id("bqt01"));
        assertThat(n.getLoaiThaoTac()).isEqualTo("SUA_HO_DAN");
        assertThat(n.getMaDoiTuong()).isEqualTo("HD951");
        assertThat(n.getKetQua()).isEqualTo(KetQuaThaoTac.THANH_CONG);
        assertThat(n.getThoiDiem()).isAfter(truoc).isBefore(LocalDateTime.now().plusSeconds(1));
        assertThat(n.getMoTa()).contains("tên chủ hộ", "số điện thoại").doesNotContain("0912345678");
    }

    @Test
    @DisplayName("Thao tác thất bại vẫn được ghi (THAT_BAI + mã lỗi) dù nghiệp vụ bị rollback; bị từ chối quyền ghi TU_CHOI")
    void thatBaiVaTuChoi() throws Exception {
        HoDan h = taoHo("HD952", "F-952");
        goi(PUT("/api/v1/ho-dan/" + h.getId() + "/ngung-hieu-luc"), dangNhap("bqt01"), Map.of("ngayNgung", "2025-01-01", "lyDo", "x"))
                .andExpect(status().isBadRequest());
        NhatKyKiemToan n = cua("HO_DAN", h.getId()).get(0);
        assertThat(n.getKetQua()).isEqualTo(KetQuaThaoTac.THAT_BAI);
        assertThat(n.getMaLoi()).isEqualTo("DU_LIEU_KHONG_HOP_LE");
        goi(PUT("/api/v1/ho-dan/" + h.getId()), dangNhap("xem01"), Map.of("tenChuHo", "Không được sửa")).andExpect(status().isForbidden());
        List<KiemToanService.NhatKyDTO> ds = json(goi(GET("/api/v1/nhat-ky-kiem-toan?ketQua=TU_CHOI"), dangNhap("admin"), null)
                .andExpect(status().isOk())).get("items").findValuesAsText("tenDangNhap").stream()
                .map(x -> new KiemToanService.NhatKyDTO(null, null, null, x, null, null, null, null, null, null, null, null, null)).toList();
        assertThat(ds).extracting(KiemToanService.NhatKyDTO::tenDangNhap).contains("xem01");
    }

    @Test
    @DisplayName("Ghi nhận thu phí và đóng góp: ghi người thu (thu01), số phiếu, GHI_NHAN_THU_PHI / GHI_NHAN_DONG_GOP")
    void thuTien() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD953", "F-953", "70.00");
        duThao();
        phatHanh();
        String t = dangNhap("thu01");
        String soPhieu = json(goi(POST("/api/v1/thu-phi"), t, thu(bangKeCua(h), 840000, ma())).andExpect(status().isCreated())).get("soPhieu").asText();
        long dot = json(goi(POST("/api/v1/dot-dong-gop"), dangNhap("phi01"), Map.of("ten", "Quỹ audit", "mucDich", "x",
                "tuNgay", LocalDate.now().toString(), "denNgay", LocalDate.now().plusDays(3).toString()))).get("id").asLong();
        goi(POST("/api/v1/dong-gop"), t, Map.of("dotDongGopId", dot, "hoDanId", h.getId(), "soTien", 50000, "hinhThuc", "TIEN_MAT",
                "maThaoTac", ma())).andExpect(status().isCreated());
        var ds = json(goi(GET("/api/v1/nhat-ky-kiem-toan?doiTuong=PHIEU_THU"), dangNhap("admin"), null)).get("items");
        assertThat(ds.size()).isEqualTo(2);
        assertThat(ds.findValuesAsText("loaiThaoTac")).containsExactlyInAnyOrder("GHI_NHAN_THU_PHI", "GHI_NHAN_DONG_GOP");
        assertThat(ds.findValuesAsText("tenDangNhap")).containsOnly("thu01");
        assertThat(ds.findValuesAsText("maDoiTuong")).contains(soPhieu);
        assertThat(ds.findValuesAsText("ketQua")).containsOnly("THANH_CONG");
    }

    @Test
    @DisplayName("Audit log chỉ đọc: không có API sửa/xóa (405), chỉ Quản trị xem (403); làm sạch JWT/mật khẩu/CCCD")
    void chiDoc() throws Exception {
        String a = dangNhap("admin");
        goi(DELETE("/api/v1/nhat-ky-kiem-toan/1"), a, null).andExpect(status().is4xxClientError());
        goi(PUT("/api/v1/nhat-ky-kiem-toan"), a, Map.of("moTa", "x")).andExpect(status().isMethodNotAllowed());
        goi(GET("/api/v1/nhat-ky-kiem-toan"), dangNhap("bqt01"), null).andExpect(status().isForbidden());
        // Repository không có hàm delete/update (kiểm tra bằng phản chiếu)
        assertThat(java.util.Arrays.stream(com.bluemoon.repository.NhatKyKiemToanRepository.class.getMethods()).map(java.lang.reflect.Method::getName))
                .noneMatch(m -> m.startsWith("delete") || m.startsWith("update"));
        String s = KiemToanService.lamSach("token=abc Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.xyz matKhau=BlueMoon@2026 CCCD 001200000001 SĐT 0912345678");
        assertThat(s).doesNotContain("eyJ", "BlueMoon@2026", "001200000001", "0912345678", "abc");
    }
}
