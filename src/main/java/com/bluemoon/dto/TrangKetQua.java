package com.bluemoon.dto;

import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/** Kết quả phân trang dùng chung: page tính từ 0, size 1..100. */
public record TrangKetQua<T>(List<T> items, int page, int size, long tongSo, int tongTrang) {

    public static <E, T> TrangKetQua<T> tu(Page<E> trang, Function<E, T> chuyenDoi) {
        return new TrangKetQua<>(trang.getContent().stream().map(chuyenDoi).toList(),
                trang.getNumber(), trang.getSize(), trang.getTotalElements(), trang.getTotalPages());
    }
}
