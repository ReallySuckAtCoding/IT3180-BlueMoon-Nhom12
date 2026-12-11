package com.bluemoon.security;

import com.bluemoon.model.NguoiDung;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;

/**
 * Cấp và kiểm tra JWT. Token mang id người dùng (sub), vai trò, quyền và token_version (ver).
 * Khóa bí mật đọc từ cấu hình bluemoon.jwt.secret (biến môi trường BLUEMOON_JWT_SECRET).
 */
@Component
public class JwtUtils {

    private final SecretKey khoa;
    private final long thoiHanPhut;

    public JwtUtils(@Value("${bluemoon.jwt.secret}") String biMat,
                    @Value("${bluemoon.jwt.thoi-han-phut:15}") long thoiHanPhut) {
        if (biMat.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException("bluemoon.jwt.secret phải dài ít nhất 32 byte");
        }
        this.khoa = Keys.hmacShaKeyFor(biMat.getBytes(StandardCharsets.UTF_8));
        this.thoiHanPhut = thoiHanPhut;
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
