package com.bluemoon.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.Map;

/** Lỗi nghiệp vụ có mã lỗi tiếng Việt, trả về dạng {ma_loi, thong_bao, loi_truong}. */
@Getter
public class LoiNghiepVu extends RuntimeException {

    private final HttpStatus trangThaiHttp;
    private final String maLoi;
    private final Map<String, String> loiTruong;

    public LoiNghiepVu(HttpStatus trangThaiHttp, String maLoi, String thongBao) {
        this(trangThaiHttp, maLoi, thongBao, Map.of());
    }

    public LoiNghiepVu(HttpStatus trangThaiHttp, String maLoi, String thongBao, Map<String, String> loiTruong) {
        super(thongBao);
        this.trangThaiHttp = trangThaiHttp;
        this.maLoi = maLoi;
        this.loiTruong = new LinkedHashMap<>(loiTruong);
    }

    public static LoiNghiepVu khongTimThay(String doiTuong) {
        return new LoiNghiepVu(HttpStatus.NOT_FOUND, "KHONG_TIM_THAY", "Không tìm thấy " + doiTuong + ".");
    }

    public static LoiNghiepVu xungDot(String maLoi, String thongBao) {
        return new LoiNghiepVu(HttpStatus.CONFLICT, maLoi, thongBao);
    }

    public static LoiNghiepVu xungDotTruong(String maLoi, String truong, String thongBao) {
        return new LoiNghiepVu(HttpStatus.CONFLICT, maLoi, thongBao, Map.of(truong, thongBao));
    }

    public static LoiNghiepVu duLieuSai(String truong, String thongBao) {
        return new LoiNghiepVu(HttpStatus.BAD_REQUEST, "DU_LIEU_KHONG_HOP_LE", thongBao, Map.of(truong, thongBao));
    }
}
