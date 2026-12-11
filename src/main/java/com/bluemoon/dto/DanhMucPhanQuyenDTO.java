package com.bluemoon.dto;

import java.util.List;

public record DanhMucPhanQuyenDTO(List<Muc> vaiTro, List<Muc> quyen, List<Muc> trangThaiTaiKhoan) {
    public record Muc(String ma, String ten) {
    }
}
