package com.bluemoon;

import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.HoDan;
import com.bluemoon.repository.BienDongNhanKhauRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.mock.mockito.SpyBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** S2-08: lỗi giữa chừng khi ghi biến động không để lại dữ liệu nửa vời (ranh giới @Transactional). */
class US008GiaoDichTest extends KiemThuCoSo {

    @SpyBean
    BienDongNhanKhauRepository bienDongSpy;

    @Test
    @DisplayName("S2-08: lưu sổ biến động lỗi → bản ghi cư trú không bị đóng, không có dòng biến động mới")
    void loiGiuaChungThiHoanTac() throws Exception {
        HoDan a = taoHo("HD301", "C-301");
        String t = dangNhap("bqt01");
        long nk = themNhanKhau(t, a.getId(), "Người Thử Lỗi", null, "CON", "2026-01-01");
        long soBd = bienDongRepo.count();
        doThrow(new RuntimeException("Giả lập lỗi CSDL")).when(bienDongSpy)
                .save(argThat((BienDongNhanKhau b) -> b != null && b.getLoai() == com.bluemoon.model.LoaiBienDong.CHUYEN_DI));
        goi(POST("/api/v1/bien-dong"), t, US008BienDongTest.bd(nk, "CHUYEN_DI", "2026-11-01", null, null))
                .andExpect(status().isInternalServerError());
        assertThat(cuTruRepo.findByNhanKhauIdOrderByTuNgayAsc(nk)).singleElement()
                .satisfies(c -> assertThat(c.getDenNgay()).isNull());
        assertThat(bienDongRepo.count()).isEqualTo(soBd);
    }
}
