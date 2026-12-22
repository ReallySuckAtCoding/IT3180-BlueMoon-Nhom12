package com.bluemoon.desktop;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.WritableImage;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * Chế độ tự kiểm tra bản desktop (--tu-kiem-tra[=thư mục]): chạy các luồng chính trong chính cửa sổ WebView,
 * chụp ảnh từng màn hình và ghi ket-qua-tu-kiem-tra.txt. Tài khoản lấy từ biến môi trường BLUEMOON_TK_TAI_KHOAN
 * (mặc định admin) và BLUEMOON_TK_MAT_KHAU (bắt buộc, không ghi cứng). Luồng thu phí GHI DỮ LIỆU THẬT vào CSDL đang
 * cấu hình: chỉ chạy trên CSDL demo.
 */
final class TuKiemTra {
    private static final String FILE_KQ = "ket-qua-tu-kiem-tra.txt";
    private final UngDungDesktop app;
    private final WebEngine engine;
    private final WebView view;
    private final Path thuMuc;
    private final List<String> dong = new ArrayList<>();
    private int dat, tong;

    TuKiemTra(UngDungDesktop app, WebEngine engine, WebView view, Path thuMuc) {
        this.app = app;
        this.engine = engine;
        this.view = view;
        this.thuMuc = thuMuc;
    }

    void batDau() {
        Thread t = new Thread(this::chay, "tu-kiem-tra");
        t.setDaemon(true);
        t.start();
    }

    private void chay() {
        try {
            Files.createDirectories(thuMuc);
            dong.add("BlueMoon desktop – tự kiểm tra lúc " + LocalDateTime.now().withNano(0));
            dong.add("Java " + System.getProperty("java.version") + " · JavaFX " + System.getProperty("javafx.runtime.version")
                    + " · " + System.getProperty("os.name") + " · backend " + app.backend().cauHinh().urlGoc()
                    + (app.backend().daTuKhoiDong() ? " (app tự khởi động)" : " (có sẵn)"));
            String tk = env("BLUEMOON_TK_TAI_KHOAN", "admin");
            String mk = System.getenv("BLUEMOON_TK_MAT_KHAU");
            choTai(30);
            Thread.sleep(800);
            kiem("DT-01 Mở được giao diện đăng nhập trong cửa sổ Java (không cần trình duyệt)",
                    boolJs("!!document.getElementById('form-dang-nhap') && location.pathname.endsWith('login.html')"));
            chup("01-dang-nhap");
            kiem("DT-02 Cầu nối desktop (window.bluemoonDesktop) đã gắn", boolJs("typeof window.bluemoonDesktop === 'object'"));
            if (mk == null || mk.isBlank()) {
                kiem("DT-03 Đăng nhập (thiếu BLUEMOON_TK_MAT_KHAU nên bỏ qua các bước sau)", false);
                return;
            }
            js("document.getElementById('tenDangNhap').value=" + chuoi(tk) + ";document.getElementById('matKhau').value=" + chuoi(mk)
                    + ";document.getElementById('nut-dang-nhap').click();");
            boolean vao = choJs("location.pathname.endsWith('trang-chu.html') && !!document.querySelector('.thanh-tren')", 20);
            kiem("DT-03 Đăng nhập " + tk + " qua giao diện, vào trang chủ, backend cấp phiên", vao);
            Thread.sleep(1200);
            chup("02-trang-chu");
            String[][] trang = {
                    {"ho-dan.html", "03-ho-dan", "Sprint 1 hộ dân"}, {"nhan-khau.html", "04-nhan-khau", "Sprint 2 nhân khẩu"},
                    {"ky-thu.html", "05-ky-thu", "Sprint 3 kỳ thu"}, {"thu-phi.html", "06-thu-phi", "Sprint 3 thu phí"},
                    {"tra-cuu-khoan-thu.html", "07-tra-cuu", "US-017 tra cứu"}, {"thong-ke-thu-phi.html?thang=2026-11", "08-thong-ke-phi", "US-018 thống kê phí"},
                    {"thong-ke-dong-gop.html", "09-thong-ke-dong-gop", "US-019 thống kê đóng góp"}, {"bao-cao-dan-cu.html", "10-bao-cao-dan-cu", "US-010 báo cáo dân cư"}};
            for (String[] t : trang) {
                taiTrang(t[0]);
                boolean ok = boolJs("!!document.querySelector('.thanh-tren') && !location.pathname.endsWith('403.html') && !location.pathname.endsWith('login.html')"
                        + " && !Array.from(document.querySelectorAll('.thong-bao.loi')).some(x => !x.classList.contains('an') && x.textContent.trim())");
                kiem("DT-04 Màn hình " + t[2] + " (" + t[0] + ") hiển thị, gọi API thành công", ok);
                chup(t[1]);
            }
            // US-018 qua backend từ trong WebView: kỳ 11/2026 demo có số phải thu > 0
            String tkPhi = asyncJs("const k = await goiApi('/thong-ke/phi-bat-buoc?thang=2026-11'); return k.phaiThu + '|' + k.daThu + '|' + k.soHoQuaHan;");
            kiem("DT-05 Gọi API thống kê kỳ 11/2026 từ desktop (phải thu|đã thu|hộ quá hạn = " + tkPhi + ")",
                    tkPhi != null && !tkPhi.startsWith("LOI") && !tkPhi.startsWith("0|"));
            // Luồng chính Sprint 3: thu đủ một bảng kê + gửi lặp cùng mã thao tác không tạo lần thu mới + xem phiếu
            String thu = asyncJs("const ds = await goiApi('/bang-ke?trangThai=DA_PHAT_HANH&size=1'); if (!ds.items.length) return 'KHONG_CO_BANG_KE';"
                    + "const b = ds.items[0]; const ma = maThaoTacMoi();"
                    + "const body = { bangKeId: b.id, soTien: b.tongTien, hinhThuc: 'TIEN_MAT', nguoiNop: 'Tự kiểm tra desktop', maThaoTac: ma };"
                    + "const p1 = await goiApi('/thu-phi', { method: 'POST', body }); const p2 = await goiApi('/thu-phi', { method: 'POST', body });"
                    + "return p1.soPhieu + '|' + b.maBangKe + '|' + (p1.soPhieu === p2.soPhieu && p2.daGhiTruoc === true);");
            boolean thuOk = thu != null && thu.matches("PT-\\d{6}-\\d{5}\\|.*\\|true");
            kiem("DT-06 Sprint 3: thu đủ một bảng kê, gửi lặp trả lại cùng phiếu (" + thu + ")", thuOk);
            if (thuOk) {
                String soPhieu = thu.split("\\|")[0];
                taiTrang("phieu-thu.html?so=" + soPhieu);
                kiem("DT-07 Sprint 3: xem phiếu thu " + soPhieu + " trong desktop", choJs("(document.getElementById('so-phieu')||{}).textContent === " + chuoi(soPhieu), 10));
                chup("11-phieu-thu");
                kiem("DT-08 Nút In gọi được cầu nối in của desktop", boolJs("typeof window.bluemoonDesktop.inTrang === 'function'"));
            }
            // US-010/US-020: xuất XLSX qua cầu nối lưu file
            taiTrang("bao-cao-dan-cu.html");
            String xuat = asyncJs("return await taiXuong('/bao-cao/dan-cu/xuat?loai=HO', 'bao-cao.xlsx');");
            Path f = app.cauNoi().fileCuoi();
            boolean coFile = f != null && Files.isRegularFile(f) && Files.size(f) > 100 && Files.readAllBytes(f)[0] == 'P';
            kiem("DT-09 Xuất báo cáo dân cư XLSX qua cầu nối desktop (" + xuat + ")", coFile);
            taiTrang("thong-ke-thu-phi.html?thang=2026-11");
            String xuat2 = asyncJs("return await taiXuong('/bao-cao/thu-phi/phi-bat-buoc/xuat?thang=2026-11', 'phi.xlsx');");
            Path f2 = app.cauNoi().fileCuoi();
            kiem("DT-10 Xuất báo cáo thu phí XLSX (US-020) qua cầu nối desktop (" + xuat2 + ")",
                    f2 != null && !f2.equals(f) && Files.isRegularFile(f2) && Files.size(f2) > 100);
        } catch (Exception ex) {
            kiem("Lỗi ngoài dự kiến: " + ex, false);
        } finally {
            dong.add("Tổng: " + dat + "/" + tong + " bước đạt.");
            ghi(dong, false);
            Platform.runLater(app::dongUngDung);
        }
    }

    // ---------------- tiện ích ----------------
    private static String env(String k, String macDinh) {
        String v = System.getenv(k);
        return v == null || v.isBlank() ? macDinh : v;
    }

    private void kiem(String moTa, boolean ok) {
        tong++;
        if (ok) dat++;
        dong.add((ok ? "[ĐẠT] " : "[LỖI] ") + moTa);
    }

    private <T> T fx(java.util.concurrent.Callable<T> c) throws Exception {
        CompletableFuture<T> f = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                f.complete(c.call());
            } catch (Exception ex) {
                f.completeExceptionally(ex);
            }
        });
        return f.get(30, TimeUnit.SECONDS);
    }

    private Object js(String s) throws Exception {
        return fx(() -> engine.executeScript(s));
    }

    private boolean boolJs(String s) throws Exception {
        return Boolean.TRUE.equals(js("(function(){ try { return !!(" + s + "); } catch (e) { return false; } })()"));
    }

    private boolean choJs(String s, int giay) throws Exception {
        for (int i = 0; i < giay * 4; i++) {
            if (boolJs(s)) return true;
            Thread.sleep(250);
        }
        return false;
    }

    /** Chạy đoạn async trong trang, chờ kết quả chuỗi (hoặc "LOI|thông báo"). */
    private String asyncJs(String than) throws Exception {
        js("window.__kqTuKiem = undefined; (async () => { try { window.__kqTuKiem = String(await (async () => { " + than
                + " })()); } catch (e) { window.__kqTuKiem = 'LOI|' + (e && e.message); } })();");
        for (int i = 0; i < 120; i++) {
            Object v = js("window.__kqTuKiem === undefined ? null : window.__kqTuKiem");
            if (v instanceof String s) return s;
            Thread.sleep(250);
        }
        return null;
    }

    private void taiTrang(String duongDan) throws Exception {
        fx(() -> { engine.load(app.backend().cauHinh().urlGoc() + "/" + duongDan); return null; });
        choTai(30);
        Thread.sleep(1500);
    }

    private void choTai(int giay) throws Exception {
        for (int i = 0; i < giay * 4; i++) {
            Worker.State s = fx(() -> engine.getLoadWorker().getState());
            if (s == Worker.State.SUCCEEDED) return;
            Thread.sleep(250);
        }
    }

    private void chup(String ten) {
        try {
            WritableImage img = fx(() -> view.snapshot(null, null));
            ImageIO.write(SwingFXUtils.fromFXImage(img, null), "png", thuMuc.resolve("desktop-" + ten + ".png").toFile());
        } catch (Exception ex) {
            dong.add("  (không chụp được ảnh " + ten + ": " + ex + ")");
        }
    }

    private static String chuoi(String s) {
        return "'" + s.replace("\\", "\\\\").replace("'", "\\'") + "'";
    }

    private void ghi(List<String> ds, boolean noiThem) {
        try {
            Files.write(thuMuc.resolve(FILE_KQ), ds, StandardCharsets.UTF_8, noiThem
                    ? new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.APPEND}
                    : new StandardOpenOption[]{StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING});
        } catch (IOException ignored) {
            // không ghi được kết quả thì vẫn thoát
        }
    }

    static void ghiLoiNghiem(Path thuMuc, String noiDung) {
        try {
            Files.createDirectories(thuMuc);
            Files.writeString(thuMuc.resolve(FILE_KQ), "[LỖI] Backend không sẵn sàng: " + noiDung + "\n", StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // bỏ qua
        }
    }

    /** Ghi kết quả đóng app: backend đã dừng và cổng đã được giải phóng. */
    static void ghiDong(Path thuMuc, QuanLyBackend backend, boolean daDung) {
        if (backend == null) return;
        boolean congTrong = backend.kiemTra().trangThai() == QuanLyBackend.TrangThai.CHUA_CHAY;
        String s = backend.daTuKhoiDong()
                ? ((daDung && congTrong ? "[ĐẠT] " : "[LỖI] ") + "DT-11 Đóng app: dừng tiến trình backend do app khởi động, cổng "
                + backend.cauHinh().urlGoc() + (congTrong ? " đã đóng" : " vẫn mở"))
                : "[GHI CHÚ] DT-11 Backend có sẵn từ trước nên app không dừng nó (chế độ kết nối).";
        try {
            Files.writeString(thuMuc.resolve(FILE_KQ), s + "\n", StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
            // bỏ qua
        }
    }
}
