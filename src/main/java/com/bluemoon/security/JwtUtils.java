package com.bluemoon.security;

import com.bluemoon.model.NguoiDung;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Date;
import java.util.Set;

/**
 * Cấp và kiểm tra JWT. Token mang id người dùng (sub), vai trò, quyền và token_version (ver).
 * Khóa bí mật đọc từ cấu hình bluemoon.jwt.secret (biến môi trường BLUEMOON_JWT_SECRET).
 * <p>
 * Sprint 5 – LG-01: mã nguồn không còn khóa mặc định.
 * - Không đặt khóa → sinh khóa ngẫu nhiên 64 byte cho riêng lần chạy (không ai biết trước để tự ký token).
 * - Khóa ngắn hơn 32 byte hoặc trùng khóa mặc định cũ đã công khai trong mã Sprint 1–4 → dừng khởi động.
 */
@Slf4j
@Component
public class JwtUtils {

    /** Các khóa từng nằm trong mã nguồn công khai (Sprint 1–4): coi như đã lộ, không cho dùng lại. */
    static final Set<String> KHOA_DA_LO = Set.of("chi-dung-cho-may-dev-hay-doi-bang-bien-moi-truong-0123456789");

    private final SecretKey khoa;
    private final long thoiHanPhut;
    private final boolean khoaTamThoi;

    public JwtUtils(@Value("${bluemoon.jwt.secret:}") String biMat,
                    @Value("${bluemoon.jwt.thoi-han-phut:15}") long thoiHanPhut) {
        if (biMat == null || biMat.isBlank()) {
            byte[] ngauNhien = new byte[64];
            new SecureRandom().nextBytes(ngauNhien);
            this.khoa = Keys.hmacShaKeyFor(ngauNhien);
            this.khoaTamThoi = true;
            log.warn("Chưa đặt BLUEMOON_JWT_SECRET: dùng khóa JWT ngẫu nhiên cho lần chạy này; "
                    + "mọi phiên đăng nhập sẽ hết hiệu lực khi khởi động lại.");
        } else {
            String s = biMat.trim();
            if (KHOA_DA_LO.contains(s)) {
                throw new IllegalStateException("BLUEMOON_JWT_SECRET đang dùng khóa mặc định cũ đã công khai trong mã nguồn. "
                        + "Hãy đặt một chuỗi ngẫu nhiên khác (>= 32 ký tự).");
            }
            if (s.getBytes(StandardCharsets.UTF_8).length < 32) {
                throw new IllegalStateException("BLUEMOON_JWT_SECRET phải dài ít nhất 32 byte.");
            }
            this.khoa = Keys.hmacShaKeyFor(s.getBytes(StandardCharsets.UTF_8));
            this.khoaTamThoi = false;
        }
        this.thoiHanPhut = thoiHanPhut;
    }

    /** true khi khóa được sinh ngẫu nhiên lúc khởi động (không đặt biến môi trường). */
    public boolean dungKhoaTamThoi() {
        return khoaTamThoi;
    }

    public Instant tinhThoiDiemHetHan() {
        return Instant.now().plusSeconds(thoiHanPhut * 60);
    }

    public String taoToken(NguoiDung nd, Instant hetHan) {
        return Jwts.builder()
                .subject(String.valueOf(nd.getId()))
                .claim("tdn", nd.getTenDangNhap())
                .claim("vaiTro", nd.getVaiTro() == null ? null : nd.getVaiTro().name())
                .claim("quyen", nd.quyenHieuLuc().stream().map(Enum::name).sorted().toList())
                .claim("ver", nd.getTokenVersion())
                .issuedAt(new Date())
                .expiration(Date.from(hetHan))
                .signWith(khoa)
                .compact();
    }

    /** Đọc token: trả null nếu không hợp lệ; hetHan=true nếu quá hạn. */
    public ThongTinToken doc(String token) {
        try {
            Claims c = Jwts.parser().verifyWith(khoa).build().parseSignedClaims(token).getPayload();
            Number ver = c.get("ver", Number.class);
            return new ThongTinToken(Long.valueOf(c.getSubject()), ver == null ? -1 : ver.intValue(), false);
        } catch (ExpiredJwtException e) {
            return new ThongTinToken(null, -1, true);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }

    public record ThongTinToken(Long nguoiDungId, int tokenVersion, boolean hetHan) {
    }

}
