package com.bluemoon.security;

import com.bluemoon.model.NguoiDung;
import com.bluemoon.model.TrangThaiTaiKhoan;
import com.bluemoon.repository.NguoiDungRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Xác thực Bearer JWT cho mỗi request. Ngoài chữ ký và hạn, bộ lọc đọc lại tài khoản trong CSDL:
 * token bị từ chối nếu tài khoản không còn HOAT_DONG hoặc token_version đã tăng
 * (đăng xuất, đổi mật khẩu, đổi vai trò, khóa) – thực hiện QD-04 với JWT stateless.
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    public static final String THUOC_TINH_LOI = "bluemoon.loiXacThuc";

    private final JwtUtils jwtUtils;
    private final NguoiDungRepository nguoiDungRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            JwtUtils.ThongTinToken tt = jwtUtils.doc(header.substring(7));
            if (tt == null) {
                request.setAttribute(THUOC_TINH_LOI, "TOKEN_KHONG_HOP_LE");
            } else if (tt.hetHan()) {
                request.setAttribute(THUOC_TINH_LOI, "PHIEN_HET_HAN");
            } else {
                NguoiDung nd = nguoiDungRepository.findById(tt.nguoiDungId()).orElse(null);
                if (nd == null || nd.getTrangThai() != TrangThaiTaiKhoan.HOAT_DONG
                        || nd.getTokenVersion() != tt.tokenVersion()) {
                    request.setAttribute(THUOC_TINH_LOI, "PHIEN_HET_HAN");
                } else {
                    NguoiDungHienTai hienTai = new NguoiDungHienTai(nd.getId(), nd.getTenDangNhap(),
                            nd.getVaiTro(), nd.quyenHieuLuc());
                    List<GrantedAuthority> ds = new ArrayList<>();
                    if (nd.getVaiTro() != null) {
                        ds.add(new SimpleGrantedAuthority("ROLE_" + nd.getVaiTro().name()));
                    }
                    hienTai.quyen().forEach(q -> ds.add(new SimpleGrantedAuthority(q.name())));
                    SecurityContextHolder.getContext().setAuthentication(
                            new UsernamePasswordAuthenticationToken(hienTai, null, ds));
                }
            }
        }
        chain.doFilter(request, response);
    }
}
