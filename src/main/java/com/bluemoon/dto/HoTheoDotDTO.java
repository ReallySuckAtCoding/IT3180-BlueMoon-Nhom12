package com.bluemoon.dto;

import java.math.BigDecimal;

/**
 * Một hộ trong danh sách theo đợt (AC-016B). trangThai: DA_DONG_GOP / CHUA_GHI_NHAN.
 * Không có trường số nợ: đóng góp tự nguyện không sinh công nợ (QD-11).
 */
public record HoTheoDotDTO(Long hoDanId, String maHo, String maCanHo, String tenChuHo, long soLan, BigDecimal tongDaDong,
                           String trangThai) {
}
