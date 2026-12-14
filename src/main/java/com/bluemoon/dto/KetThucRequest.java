package com.bluemoon.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** Kết thúc một khoảng tạm trú/tạm vắng: denNgay là ngày đầu tiên không còn hiệu lực. */
public record KetThucRequest(@NotNull(message = "Nhập ngày kết thúc.") LocalDate denNgay) {
}
