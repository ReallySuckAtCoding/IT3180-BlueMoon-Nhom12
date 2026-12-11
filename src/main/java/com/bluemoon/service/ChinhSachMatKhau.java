package com.bluemoon.service;

import com.bluemoon.exception.LoiNghiepVu;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * Chính sách mật khẩu theo QD-03 (đề xuất, chờ nhóm chốt): tối thiểu N ký tự (mặc định 12),
 * không bắt buộc chữ hoa/ký tự đặc biệt, cho phép khoảng trắng, tối đa 72 byte (giới hạn BCrypt).
 */
@Component
public class ChinhSachMatKhau {

    private final int doDaiToiThieu;

    public ChinhSachMatKhau(@Value("${bluemoon.mat-khau.do-dai-toi-thieu:12}") int doDaiToiThieu) {
        this.doDaiToiThieu = doDaiToiThieu;
    }

    public int getDoDaiToiThieu() {
        return doDaiToiThieu;
    }

    public void kiemTra(String truong, String matKhau) {
        if (matKhau == null || matKhau.codePointCount(0, matKhau.length()) < doDaiToiThieu) {
            throw LoiNghiepVu.duLieuSai(truong, "Mật khẩu cần ít nhất " + doDaiToiThieu + " ký tự.");
        }
        if (matKhau.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw LoiNghiepVu.duLieuSai(truong, "Mật khẩu quá dài (tối đa 72 byte).");
        }
    }
}
