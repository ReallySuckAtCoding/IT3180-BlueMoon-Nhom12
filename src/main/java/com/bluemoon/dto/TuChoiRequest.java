package com.bluemoon.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record TuChoiRequest(
        @NotBlank(message = "Nhập lý do từ chối.") @Size(max = 255, message = "Lý do tối đa 255 ký tự.")
        String lyDo) {
}
