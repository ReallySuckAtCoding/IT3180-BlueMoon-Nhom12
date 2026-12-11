package com.bluemoon.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ThongBao(@JsonProperty("thong_bao") String thongBao) {
}
