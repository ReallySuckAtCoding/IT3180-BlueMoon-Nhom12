package com.bluemoon.service;

import com.bluemoon.exception.LoiNghiepVu;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Chống dò mật khẩu: sai 5 lần liên tiếp thì tạm chặn tên đăng nhập đó 5 phút (429).
 * Đếm trong bộ nhớ vì ứng dụng chạy một máy; khởi động lại thì bộ đếm về 0.
 * Đếm cả tên không tồn tại để không lộ tài khoản nào có thật.
 */
@Component
public class GioiHanDangNhap {

    static final int SO_LAN_TOI_DA = 5;
    static final Duration THOI_GIAN_CHAN = Duration.ofMinutes(5);
    private static final int SO_TEN_TOI_DA = 10_000;

    private record LanSai(int soLan, Instant lanCuoi) {
        boolean hetHan() {
            return Instant.now().isAfter(lanCuoi.plus(THOI_GIAN_CHAN));
        }
    }

    private final Map<String, LanSai> theoTen = new ConcurrentHashMap<>();

    public void kiemTra(String tenDangNhap) {
        LanSai l = theoTen.get(tenDangNhap);
        if (l != null && l.soLan() >= SO_LAN_TOI_DA && !l.hetHan()) {
            throw new LoiNghiepVu(HttpStatus.TOO_MANY_REQUESTS, "DANG_NHAP_SAI_QUA_NHIEU",
                    "Bạn đã nhập sai " + SO_LAN_TOI_DA + " lần liên tiếp. Vui lòng thử lại sau "
                            + THOI_GIAN_CHAN.toMinutes() + " phút.");
        }
    }

    public void ghiSai(String tenDangNhap) {
        if (theoTen.size() >= SO_TEN_TOI_DA) theoTen.values().removeIf(LanSai::hetHan);
        theoTen.compute(tenDangNhap, (k, l) -> new LanSai(l == null || l.hetHan() ? 1 : l.soLan() + 1, Instant.now()));
    }

    public void xoa(String tenDangNhap) {
        theoTen.remove(tenDangNhap);
    }
}
