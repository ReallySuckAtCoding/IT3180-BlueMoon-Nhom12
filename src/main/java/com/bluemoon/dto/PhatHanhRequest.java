package com.bluemoon.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/** MH-04: BQT bắt buộc nhập hạn nộp khi phát hành (AC-014A, QD-14). */
public record PhatHanhRequest(@NotNull(message = "Vui lòng chọn ngày hạn nộp tiền trước khi phát hành.") LocalDate hanNop) {
}
