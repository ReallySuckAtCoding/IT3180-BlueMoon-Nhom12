package com.bluemoon.security;

import com.bluemoon.exception.LoiNghiepVu;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/** Tiện ích lấy người dùng của phiên hiện tại. */
public final class BaoMat {

    private BaoMat() {
    }

    public static NguoiDungHienTai hienTai() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !(a.getPrincipal() instanceof NguoiDungHienTai nd)) {
            throw new LoiNghiepVu(HttpStatus.UNAUTHORIZED, "CHUA_DANG_NHAP", "Vui lòng đăng nhập để tiếp tục.");
        }
        return nd;
    }

    public static Long idHienTai() {
        return hienTai().id();
    }
}
