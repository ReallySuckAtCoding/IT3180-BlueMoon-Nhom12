package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiBangKe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-015 Ghi nhận thu phí bắt buộc – AC-015A…D (S3-15, S3-17). AC-015E ở US015KhoiPhucGiaoDichTest. */
class US015ThuPhiBatBuocTest extends KiemThuThuPhiCoSo {

    private long bangKe960() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD951", "A-951", "80.00");
        duThao();
        phatHanh();
        return bangKeCua(h);
    }

    @Test
    @DisplayName("AC-015A: thu đủ 960.000 với mã thao tác duy nhất → 1 giao dịch, 1 phiếu thu 2 dòng 400.000 và 560.000, còn thiếu 0")
    void ac015a_thuDu() throws Exception {
        long id = bangKe960();
        String t = dangNhap("thu01");
        String m = ma();
        goi(POST("/api/v1/thu-phi"), t, thu(id, 960000, m))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.soPhieu").value(org.hamcrest.Matchers.matchesPattern("PT-\\d{6}-\\d{5}")))
                .andExpect(jsonPath("$.maGiaoDich").value(org.hamcrest.Matchers.matchesPattern("GD-\\d{6}-\\d{5}")))
                .andExpect(jsonPath("$.maThaoTac").value(m))
                .andExpect(jsonPath("$.loai").value("BAT_BUOC"))
                .andExpect(jsonPath("$.tongTien").value(960000))
                .andExpect(jsonPath("$.tongTienBangChu").value("Chín trăm sáu mươi nghìn đồng"))
                .andExpect(jsonPath("$.chiTiet.length()").value(2))
                .andExpect(jsonPath("$.chiTiet[0].soTien").value(400000))
                .andExpect(jsonPath("$.chiTiet[1].soTien").value(560000))
                .andExpect(jsonPath("$.tenNguoiThu").value("Người dùng thu01"))
                .andExpect(jsonPath("$.daGhiTruoc").value(false));
        goi(GET("/api/v1/bang-ke/" + id), t, null)
                .andExpect(jsonPath("$.trangThai").value("DA_NOP"))
                .andExpect(jsonPath("$.conThieu").value(0))
                .andExpect(jsonPath("$.dong[0].conThieu").value(0))
                .andExpect(jsonPath("$.dong[1].conThieu").value(0))
                .andExpect(jsonPath("$.soPhieu").exists());
        assertThat(giaoDichThuPhiRepo.count()).isEqualTo(1);
        assertThat(phanBoRepo.count()).isEqualTo(2);
        assertThat(phieuThuRepo.count()).isEqualTo(1);
        assertThat(nhatKyRepo.findAll()).anyMatch(n -> n.getHanhDong().equals("THU_PHI_BAT_BUOC"));
        // Không có quyền THU_TIEN → 403; xem phiếu cần KHOAN_THU_XEM
        String soPhieu = phieuThuRepo.findAll().get(0).getSoPhieu();
        goi(GET("/api/v1/phieu-thu/" + soPhieu), dangNhap("xemphi01"), null).andExpect(status().isOk())
                .andExpect(jsonPath("$.nguon").value(org.hamcrest.Matchers.startsWith("BK-")));
        goi(GET("/api/v1/phieu-thu/" + soPhieu), dangNhap("bqt01"), null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-015B: nhập 500.000, 0, số âm, lớn hơn 960.000 hoặc số lẻ → từ chối, không ghi giao dịch, không đổi trạng thái")
    void ac015b_soTienSai() throws Exception {
        long id = bangKe960();
        String t = dangNhap("thu01");
        for (Object sai : List.of(500000, 0, -960000, 960001, 959999.5)) {
            goi(POST("/api/v1/thu-phi"), t, thu(id, sai, ma()))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.ma_loi").value("SO_TIEN_KHONG_KHOP"))
                    .andExpect(jsonPath("$.thong_bao").value("Số tiền thực nhận phải bằng đúng tổng số tiền phải thu của bảng kê (960.000 đ). "
                            + "Hệ thống chưa hỗ trợ thu một phần hoặc thu thừa."));
        }
        goi(POST("/api/v1/thu-phi"), t, Map.of("bangKeId", id, "soTien", 960000, "maThaoTac", ma()))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.loi_truong.hinhThuc").value("Vui lòng chọn hình thức thanh toán."));
        assertThat(giaoDichThuPhiRepo.count()).isZero();
        assertThat(phieuThuRepo.count()).isZero();
        assertThat(bangKeRepo.findById(id).orElseThrow().getTrangThai()).isEqualTo(TrangThaiBangKe.DA_PHAT_HANH);
        // Bảng kê còn dự thảo thì chưa thu được; phi01 (không có THU_TIEN) bị 403
        HoDan h2 = hoDienTich("HD952", "A-952", "50.00");
        duThao();
        goi(POST("/api/v1/thu-phi"), t, thu(bangKeCua(h2), 600000, ma()))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.ma_loi").value("BANG_KE_CHUA_PHAT_HANH"));
        goi(POST("/api/v1/thu-phi"), dangNhap("phi01"), thu(id, 960000, ma())).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("AC-015C: gửi lại cùng mã thao tác → trả kết quả cũ cùng số phiếu; mã mới cho bảng kê đã nộp → từ chối; không có phiếu mới")
    void ac015c_chongTrung() throws Exception {
        long id = bangKe960();
        String t = dangNhap("thu01");
        String m = ma();
        String soPhieu = json(goi(POST("/api/v1/thu-phi"), t, thu(id, 960000, m)).andExpect(status().isCreated())).get("soPhieu").asText();
        goi(POST("/api/v1/thu-phi"), t, thu(id, 960000, m))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soPhieu").value(soPhieu))
                .andExpect(jsonPath("$.daGhiTruoc").value(true));
        goi(POST("/api/v1/thu-phi"), t, thu(id, 960000, ma()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.ma_loi").value("BANG_KE_DA_NOP"))
                .andExpect(jsonPath("$.thong_bao").value("Bảng kê này đã được thu hoàn tất trước đó (Mã phiếu: " + soPhieu
                        + "). Không tạo giao dịch trùng lặp."));
        assertThat(giaoDichThuPhiRepo.count()).isEqualTo(1);
        assertThat(phieuThuRepo.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("AC-015D: hai nhân sự gửi đồng thời hai mã thao tác khác nhau → chỉ một thành công, yêu cầu kia nhận Đã nộp")
    void ac015d_dongThoi() throws Exception {
        long id = bangKe960();
        String t1 = dangNhap("thu01"), t2 = dangNhap("admin");
        CountDownLatch cho = new CountDownLatch(1);
        ExecutorService ex = Executors.newFixedThreadPool(2);
        List<Future<MvcResult>> kq = new ArrayList<>();
        for (String t : List.of(t1, t2)) {
            Callable<MvcResult> c = () -> {
                cho.await();
                return goi(POST("/api/v1/thu-phi"), t, thu(id, 960000, ma())).andReturn();
            };
            kq.add(ex.submit(c));
        }
        cho.countDown();
        List<Integer> ma = new ArrayList<>();
        for (Future<MvcResult> f : kq) ma.add(f.get().getResponse().getStatus());
        ex.shutdown();
        assertThat(ma).containsExactlyInAnyOrder(201, 409);
        assertThat(giaoDichThuPhiRepo.count()).isEqualTo(1);
        assertThat(phieuThuRepo.count()).isEqualTo(1);
        assertThat(phanBoRepo.count()).isEqualTo(2);
    }
}
