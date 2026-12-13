package com.bluemoon.dto;

import com.bluemoon.model.BienDongNhanKhau;
import com.bluemoon.model.LoaiBienDong;
import com.bluemoon.model.QuanHeChuHo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record BienDongDTO(Long id, Long nhanKhauId, String maNhanKhau, String hoTen, LoaiBienDong loai,
                          LocalDate ngayHieuLuc, String maHoCu, String maHoMoi, QuanHeChuHo quanHeCu,
                          QuanHeChuHo quanHeMoi, String lyDo, LocalDateTime thoiDiemGhi) {

    public static BienDongDTO tu(BienDongNhanKhau b) {
        return new BienDongDTO(b.getId(), b.getNhanKhau().getId(), b.getNhanKhau().getMaNhanKhau(),
                b.getNhanKhau().getHoTen(), b.getLoai(), b.getNgayHieuLuc(),
                b.getHoCu() == null ? null : b.getHoCu().getMaHo(), b.getHoMoi() == null ? null : b.getHoMoi().getMaHo(),
                b.getQuanHeCu(), b.getQuanHeMoi(), b.getLyDo(), b.getCreatedAt());
    }
}
