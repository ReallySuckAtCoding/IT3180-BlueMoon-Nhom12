package com.bluemoon;

import com.bluemoon.model.HoDan;
import com.bluemoon.model.TrangThaiBangKe;
import com.bluemoon.repository.PhanBoThuPhiRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.SpyBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyIterable;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.reset;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** BM-US-015 AC-015E: lỗi sau bước ghi giao dịch, trước khi ghi phân bổ/phiếu thu → hoàn tác toàn bộ. */
class US015KhoiPhucGiaoDichTest extends KiemThuThuPhiCoSo {

    @SpyBean
    private PhanBoThuPhiRepository phanBoSpy;

    @AfterEach
    void boGiaLap() {
        reset(phanBoSpy);
    }

    @Test
    @DisplayName("AC-015E: mô phỏng lỗi khi ghi phân bổ → không còn giao dịch, không phiếu mồ côi, bảng kê vẫn Chưa nộp")
    void ac015e_hoanTac() throws Exception {
        haiLoaiPhiMau();
        HoDan h = hoDienTich("HD961", "A-961", "80.00");
        duThao();
        phatHanh();
        long id = bangKeCua(h);
        doThrow(new IllegalStateException("Mô phỏng mất kết nối CSDL khi ghi phân bổ")).when(phanBoSpy).saveAll(anyIterable());
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(id, 960000, ma()))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.ma_loi").exists());
        assertThat(giaoDichThuPhiRepo.count()).isZero();
        assertThat(phanBoRepo.count()).isZero();
        assertThat(phieuThuRepo.count()).isZero();
        assertThat(bangKeRepo.findById(id).orElseThrow().getTrangThai()).isEqualTo(TrangThaiBangKe.DA_PHAT_HANH);
        assertThat(nhatKyRepo.findAll()).noneMatch(n -> n.getHanhDong().equals("THU_PHI_BAT_BUOC"));
        // Hết lỗi thì thu lại bình thường, đúng một giao dịch
        reset(phanBoSpy);
        goi(POST("/api/v1/thu-phi"), dangNhap("thu01"), thu(id, 960000, ma())).andExpect(status().isCreated());
        assertThat(giaoDichThuPhiRepo.count()).isEqualTo(1);
    }
}
