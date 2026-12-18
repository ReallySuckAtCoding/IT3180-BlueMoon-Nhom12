package com.bluemoon.desktop;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Properties;

/**
 * Cấu hình bản desktop. Thứ tự ưu tiên: biến môi trường (DB_URL, DB_USERNAME, DB_PASSWORD, BLUEMOON_JWT_SECRET,
 * BLUEMOON_PORT, BLUEMOON_BACKEND_JAR, BLUEMOON_CHE_DO) → file ~/.bluemoon/bluemoon-desktop.properties → mặc định.
 * Không có mật khẩu hay khóa bí mật nào ghi cứng trong mã: mật khẩu MySQL do người dùng nhập (hộp Cấu hình) hoặc đặt biến
 * môi trường; khóa JWT nếu chưa có được sinh ngẫu nhiên lần đầu và lưu vào file cấu hình của chính người dùng.
 */
public final class CauHinhDesktop {
    public static final String URL_MAC_DINH =
            "jdbc:mysql://localhost:3306/bluemoon_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Ho_Chi_Minh&characterEncoding=UTF-8";

    /** Chế độ: TU_DONG = có backend sẵn thì kết nối, không thì tự khởi động; KET_NOI = chỉ kết nối, không khởi động. */
    public enum CheDo { TU_DONG, KET_NOI }

    private final Path thuMuc;
    private final Path file;
    private boolean coFile;
    String dbUrl = URL_MAC_DINH;
    String dbUser = "root";
    String dbPassword = "";
    String jwtSecret;
    int cong = 8080;
    String backendJar;
    CheDo cheDo = CheDo.TU_DONG;

    CauHinhDesktop(Path thuMuc) {
        this.thuMuc = thuMuc;
        this.file = thuMuc.resolve("bluemoon-desktop.properties");
    }

    public static CauHinhDesktop tai() {
        String tm = System.getenv("BLUEMOON_DESKTOP_HOME");
        Path thuMuc = tm != null && !tm.isBlank() ? Paths.get(tm) : Paths.get(System.getProperty("user.home"), ".bluemoon");
        CauHinhDesktop c = new CauHinhDesktop(thuMuc);
        c.docFile();
        c.apBienMoiTruong(System.getenv());
        return c;
    }

    void docFile() {
        if (!Files.isRegularFile(file)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8));
        } catch (IOException ex) {
            return;
        }
        coFile = true;
        dbUrl = p.getProperty("db.url", dbUrl);
        dbUser = p.getProperty("db.username", dbUser);
        dbPassword = p.getProperty("db.password", dbPassword);
        jwtSecret = p.getProperty("jwt.secret", jwtSecret);
        cong = Integer.parseInt(p.getProperty("server.port", String.valueOf(cong)).trim());
        backendJar = p.getProperty("backend.jar", backendJar);
        cheDo = CheDo.valueOf(p.getProperty("che-do", cheDo.name()).trim().toUpperCase());
    }

    void apBienMoiTruong(Map<String, String> env) {
        if (co(env, "DB_URL")) dbUrl = env.get("DB_URL");
        if (co(env, "DB_USERNAME")) dbUser = env.get("DB_USERNAME");
        if (env.containsKey("DB_PASSWORD")) dbPassword = env.get("DB_PASSWORD");
        if (co(env, "BLUEMOON_JWT_SECRET")) jwtSecret = env.get("BLUEMOON_JWT_SECRET");
        if (co(env, "BLUEMOON_PORT")) cong = Integer.parseInt(env.get("BLUEMOON_PORT").trim());
        if (co(env, "BLUEMOON_BACKEND_JAR")) backendJar = env.get("BLUEMOON_BACKEND_JAR");
        if (co(env, "BLUEMOON_CHE_DO")) cheDo = CheDo.valueOf(env.get("BLUEMOON_CHE_DO").trim().toUpperCase());
    }

    private static boolean co(Map<String, String> env, String k) {
        return env.get(k) != null && !env.get(k).isBlank();
    }

    /** Lần chạy đầu: chưa có file cấu hình và chưa đặt biến môi trường DB → nên hiện hộp Cấu hình kết nối. */
    public boolean canHoiCauHinh() {
        return !coFile && System.getenv("DB_URL") == null && System.getenv("DB_PASSWORD") == null;
    }

    /** Khóa JWT: dùng giá trị đã cấu hình; nếu chưa có thì sinh ngẫu nhiên 48 byte (≥ 32 ký tự theo yêu cầu backend). */
    public String khoaJwt() {
        if (jwtSecret == null || jwtSecret.length() < 32) {
            byte[] b = new byte[48];
            new SecureRandom().nextBytes(b);
            jwtSecret = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
        }
        return jwtSecret;
    }

    /** Lưu cấu hình vào thư mục người dùng (quyền đọc chỉ cho chủ tài khoản nếu hệ điều hành hỗ trợ). */
    public void luu(boolean luuMatKhau) throws IOException {
        Files.createDirectories(thuMuc);
        Properties p = new Properties();
        p.setProperty("db.url", dbUrl);
        p.setProperty("db.username", dbUser);
        if (luuMatKhau) p.setProperty("db.password", dbPassword);
        p.setProperty("jwt.secret", khoaJwt());
        p.setProperty("server.port", String.valueOf(cong));
        p.setProperty("che-do", cheDo.name());
        if (backendJar != null) p.setProperty("backend.jar", backendJar);
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(new java.io.OutputStreamWriter(out, java.nio.charset.StandardCharsets.UTF_8),
                    "BlueMoon desktop - cau hinh cua nguoi dung nay. Khong chia se file nay.");
        }
        try {
            Files.setPosixFilePermissions(file, java.nio.file.attribute.PosixFilePermissions.fromString("rw-------"));
        } catch (UnsupportedOperationException | IOException ignored) {
            // Windows: file nằm trong thư mục hồ sơ người dùng
        }
        coFile = true;
    }

    public Path thuMuc() { return thuMuc; }
    public Path file() { return file; }
    public String urlGoc() { return "http://127.0.0.1:" + cong; }
}
