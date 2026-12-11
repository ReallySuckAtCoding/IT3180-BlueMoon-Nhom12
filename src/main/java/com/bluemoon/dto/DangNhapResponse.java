package com.bluemoon.dto;

import java.time.Instant;

public record DangNhapResponse(String token, Instant hetHanLuc, TaiKhoanDTO nguoiDung) {
}
