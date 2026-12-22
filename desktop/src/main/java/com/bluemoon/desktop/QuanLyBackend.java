package com.bluemoon.desktop;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Khởi động / kết nối backend Spring Boot cục bộ cho bản desktop (S4-DT-01).
 * - Kiểm tra GET /api/v1/he-thong/suc-khoe trước khi hiện giao diện: 200 = sẵn sàng; 503 = backend chạy nhưng CSDL lỗi.
 * - Tự khởi động `java -jar bluemoon-backend.jar` làm tiến trình con, chỉ nghe 127.0.0.1; thông tin CSDL truyền qua biến
 *   môi trường của tiến trình con (không nằm trên dòng lệnh). Nhật ký ghi ~/.bluemoon/logs/backend.log.
 * - Đóng app → dừng tiến trình con (destroy, chờ 15 giây, rồi destroyForcibly) để giải phóng cổng và kết nối CSDL.
 */
public final class QuanLyBackend {
    public enum TrangThai { SAN_SANG, CSDL_LOI, CHUA_CHAY }

    public record KetQuaKiemTra(TrangThai trangThai, String thongBao, String phienBan) {
    }

    private final CauHinhDesktop cauHinh;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2))
            .proxy(java.net.ProxySelector.of(null)).build();
    private Process tienTrinh;
    private Path fileNhatKy;
    private boolean tuKhoiDong;

    public QuanLyBackend(CauHinhDesktop cauHinh) {
        this.cauHinh = cauHinh;
    }

    public KetQuaKiemTra kiemTra() {
        try {
            HttpResponse<String> r = http.send(HttpRequest.newBuilder(URI.create(cauHinh.urlGoc() + "/api/v1/he-thong/suc-khoe"))
                    .timeout(Duration.ofSeconds(4)).GET().build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            return phanTich(r.statusCode(), r.body());
        } catch (ConnectException ex) {
            return new KetQuaKiemTra(TrangThai.CHUA_CHAY, "Backend chưa chạy ở " + cauHinh.urlGoc(), null);
        } catch (IOException ex) {
            return new KetQuaKiemTra(TrangThai.CHUA_CHAY, "Chưa kết nối được backend: " + ex.getClass().getSimpleName(), null);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return new KetQuaKiemTra(TrangThai.CHUA_CHAY, "Bị hủy", null);
        }
    }

    /** Đọc phản hồi điểm sức khỏe (không dùng thư viện JSON để vỏ desktop gọn nhẹ). */
    static KetQuaKiemTra phanTich(int ma, String body) {
        String phienBan = truong(body, "phienBan");
        if (ma == 200 && "UP".equals(truong(body, "trangThai"))) return new KetQuaKiemTra(TrangThai.SAN_SANG, "Sẵn sàng", phienBan);
        if (ma == 503) {
            String tb = truong(body, "thong_bao");
            return new KetQuaKiemTra(TrangThai.CSDL_LOI, tb == null ? "Backend không kết nối được CSDL." : tb, phienBan);
        }
        return new KetQuaKiemTra(TrangThai.CHUA_CHAY, "Cổng " + ma + " không phải backend BlueMoon (HTTP " + ma + ").", null);
    }

    static String truong(String json, String ten) {
        if (json == null) return null;
        Matcher m = Pattern.compile("\"" + Pattern.quote(ten) + "\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(json);
        return m.find() ? m.group(1).replace("\\\"", "\"") : null;
    }

    /** Tìm file jar backend: cấu hình → <thư mục app>/backend/ → ../target (khi chạy từ mã nguồn). */
    public Path timJarBackend() {
        List<Path> ung = new ArrayList<>();
        if (cauHinh.backendJar != null) ung.add(Paths.get(cauHinh.backendJar));
        try {
            Path jarDesktop = Paths.get(QuanLyBackend.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            Path thuMucApp = Files.isDirectory(jarDesktop) ? jarDesktop.getParent() : jarDesktop.getParent();
            ung.add(thuMucApp.resolve("backend").resolve("bluemoon-backend.jar"));
            Path goc = thuMucApp.getParent() == null ? null : thuMucApp.getParent().getParent();
            if (goc != null && Files.isDirectory(goc.resolve("target"))) {
                try (var s = Files.list(goc.resolve("target"))) {
                    s.filter(p -> p.getFileName().toString().matches("bluemoon-nhom12-.*\\.jar")).forEach(ung::add);
                }
            }
        } catch (Exception ignored) {
            // bỏ qua, dùng các vị trí còn lại
        }
        return ung.stream().filter(Files::isRegularFile).findFirst().orElse(null);
    }

    static Path javaHienTai() {
        String tenFile = System.getProperty("os.name", "").toLowerCase().contains("win") ? "java.exe" : "java";
        return Paths.get(System.getProperty("java.home"), "bin", tenFile);
    }

    /** Khởi động backend làm tiến trình con. Ném IllegalStateException kèm thông báo dễ hiểu nếu thiếu jar/java. */
    public void khoiDong() throws IOException {
        Path jar = timJarBackend();
        if (jar == null) {
            throw new IllegalStateException("Không tìm thấy file backend (bluemoon-backend.jar). Đặt BLUEMOON_BACKEND_JAR hoặc "
                    + "khóa backend.jar trong " + cauHinh.file() + ".");
        }
        Path java = javaHienTai();
        if (!Files.isRegularFile(java)) {
            throw new IllegalStateException("Bộ Java đóng gói không có " + java + ". Khi dùng jpackage cần giữ lệnh java "
                    + "(--jlink-options không có --strip-native-commands), xem desktop/README-desktop.md.");
        }
        Path thuMucLog = cauHinh.thuMuc().resolve("logs");
        Files.createDirectories(thuMucLog);
        fileNhatKy = thuMucLog.resolve("backend.log");
        ProcessBuilder pb = new ProcessBuilder(java.toString(), "-Duser.timezone=Asia/Ho_Chi_Minh", "-Dfile.encoding=UTF-8",
                "-jar", jar.toString(),
                "--server.port=" + cauHinh.cong, "--server.address=127.0.0.1",
                // Cho phép backend vẫn lên khi MySQL lỗi để điểm sức khỏe báo lỗi cấu hình rõ ràng
                "--spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect");
        Map<String, String> env = pb.environment();
        env.put("DB_URL", cauHinh.dbUrl);
        env.put("DB_USERNAME", cauHinh.dbUser);
        env.put("DB_PASSWORD", cauHinh.dbPassword == null ? "" : cauHinh.dbPassword);
        env.put("BLUEMOON_JWT_SECRET", cauHinh.khoaJwt());
        pb.redirectErrorStream(true);
        pb.redirectOutput(ProcessBuilder.Redirect.to(fileNhatKy.toFile()));
        tienTrinh = pb.start();
        tuKhoiDong = true;
    }

    /** Chờ backend sẵn sàng tối đa `giay` giây; báo tiến độ qua `tienDo`. */
    public KetQuaKiemTra choSanSang(int giay, Consumer<String> tienDo) throws InterruptedException {
        long het = System.nanoTime() + TimeUnit.SECONDS.toNanos(giay);
        KetQuaKiemTra kq = kiemTra();
        int lan = 0;
        while (kq.trangThai() == TrangThai.CHUA_CHAY && System.nanoTime() < het) {
            if (tienTrinh != null && !tienTrinh.isAlive()) {
                return new KetQuaKiemTra(TrangThai.CHUA_CHAY, "Backend dừng khi khởi động (mã " + tienTrinh.exitValue() + "). "
                        + goiYTuNhatKy(), null);
            }
            Thread.sleep(1000);
            if (tienDo != null) tienDo.accept("Đang khởi động backend… " + (++lan) + " giây");
            kq = kiemTra();
        }
        return kq;
    }

    /** Gợi ý theo nhật ký (sai mật khẩu, MySQL chưa chạy, chưa nạp CSDL, trùng cổng). */
    public String goiYTuNhatKy() {
        String log = duoiNhatKy(200);
        if (log.contains("Access denied for user")) return "MySQL từ chối tài khoản: kiểm tra DB_USERNAME/DB_PASSWORD.";
        if (log.contains("Communications link failure") || log.contains("Connection refused")) return "Không kết nối được MySQL: kiểm tra MySQL đã chạy và DB_URL.";
        if (log.contains("Unknown database")) return "Chưa có CSDL bluemoon_db: chạy các script trong thư mục database/.";
        if (log.contains("Port") && log.contains("already in use")) return "Cổng " + cauHinh.cong + " đang bị chương trình khác dùng: đổi server.port.";
        return "Xem nhật ký: " + fileNhatKy;
    }

    public String duoiNhatKy(int soDong) {
        if (fileNhatKy == null || !Files.isRegularFile(fileNhatKy)) return "";
        try {
            List<String> ds = Files.readAllLines(fileNhatKy, StandardCharsets.UTF_8);
            return String.join("\n", ds.subList(Math.max(0, ds.size() - soDong), ds.size()));
        } catch (IOException ex) {
            return "";
        }
    }

    /** Dừng backend nếu chính app đã khởi động nó; backend có sẵn từ trước (chế độ kết nối) được giữ nguyên. */
    public boolean dung() {
        if (tienTrinh == null || !tuKhoiDong) return false;
        if (tienTrinh.isAlive()) {
            tienTrinh.destroy();
            try {
                if (!tienTrinh.waitFor(15, TimeUnit.SECONDS)) {
                    tienTrinh.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
                }
            } catch (InterruptedException ex) {
                tienTrinh.destroyForcibly();
                Thread.currentThread().interrupt();
            }
        }
        return !tienTrinh.isAlive();
    }

    public boolean daTuKhoiDong() { return tuKhoiDong; }
    public Path fileNhatKy() { return fileNhatKy; }
    public CauHinhDesktop cauHinh() { return cauHinh; }
}
