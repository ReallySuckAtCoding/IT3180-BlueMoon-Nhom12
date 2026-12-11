package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record NgungHieuLucRequest(
        @NotNull(message = "Nhập ngày ngừng hiệu lực.") LocalDate ngayNgung,
        @NotBlank(message = "Nhập lý do.") @Size(max = 255, message = "Lý do tối đa 255 ký tự.") String lyDo) {
}
