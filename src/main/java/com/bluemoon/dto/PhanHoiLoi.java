package com.bluemoon.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.Map;

/** Định dạng lỗi chung của API (quy ước S1-01): {ma_loi, thong_bao, loi_truong, thoi_diem}. */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record PhanHoiLoi(
        @JsonProperty("ma_loi") String maLoi,
        @JsonProperty("thong_bao") String thongBao,
        @JsonProperty("loi_truong") Map<String, String> loiTruong,
        @JsonProperty("thoi_diem") OffsetDateTime thoiDiem) {

    public static PhanHoiLoi of(String maLoi, String thongBao) {
        return new PhanHoiLoi(maLoi, thongBao, Map.of(), OffsetDateTime.now());
    }

    public static PhanHoiLoi of(String maLoi, String thongBao, Map<String, String> loiTruong) {
        return new PhanHoiLoi(maLoi, thongBao, loiTruong, OffsetDateTime.now());
    }
}
