package com.bluemoon.desktop;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Kiểm thử đơn vị vỏ desktop (không cần màn hình, không cần JavaFX chạy). */
class QuanLyBackendTest {

    @Test
    void phanTichSucKhoe() {
        assertEquals(QuanLyBackend.TrangThai.SAN_SANG,
                QuanLyBackend.phanTich(200, "{\"trangThai\":\"UP\",\"csdl\":\"OK\",\"phienBan\":\"0.4.0-sprint4\"}").trangThai());
        QuanLyBackend.KetQuaKiemTra loi = QuanLyBackend.phanTich(503,
                "{\"trangThai\":\"DOWN\",\"csdl\":\"LOI\",\"ma_loi\":\"CSDL_KHONG_KET_NOI\",\"thong_bao\":\"Không kết nối được MySQL.\"}");
        assertEquals(QuanLyBackend.TrangThai.CSDL_LOI, loi.trangThai());
        assertEquals("Không kết nối được MySQL.", loi.thongBao());
        assertEquals(QuanLyBackend.TrangThai.CHUA_CHAY, QuanLyBackend.phanTich(404, "<html>").trangThai());
    }

    @Test
    void cauHinhUuTienBienMoiTruongVaKhongGhiCungBiMat(@TempDir Path tm) throws Exception {
        CauHinhDesktop c = new CauHinhDesktop(tm);
        c.docFile();
        assertEquals("root", c.dbUser);
        assertEquals("", c.dbPassword);
        c.apBienMoiTruong(Map.of("DB_USERNAME", "bm", "DB_PASSWORD", "mat-khau-thu", "BLUEMOON_PORT", "18080"));
        assertEquals("bm", c.dbUser);
        assertEquals(18080, c.cong);
        String k1 = c.khoaJwt();
        assertTrue(k1.length() >= 32);
        assertNotEquals(k1, new CauHinhDesktop(tm).khoaJwt(), "khóa JWT sinh ngẫu nhiên, không cố định");
        c.luu(false);
        String noiDung = Files.readString(c.file());
        assertFalse(noiDung.contains("mat-khau-thu"), "không lưu mật khẩu khi người dùng bỏ chọn");
        CauHinhDesktop doc = new CauHinhDesktop(tm);
        doc.docFile();
        assertEquals(k1, doc.khoaJwt());
        assertEquals(18080, doc.cong);
    }
}
