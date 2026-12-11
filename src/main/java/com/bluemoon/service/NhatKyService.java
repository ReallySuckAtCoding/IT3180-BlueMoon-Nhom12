package com.bluemoon.service;

import com.bluemoon.model.NhatKyHoatDong;
import com.bluemoon.repository.NhatKyHoatDongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NhatKyService {

    private final NhatKyHoatDongRepository repository;

    public void ghi(Long nguoiThucHienId, String hanhDong, String doiTuong, Long doiTuongId, String noiDung) {
        NhatKyHoatDong nk = new NhatKyHoatDong();
        nk.setNguoiThucHienId(nguoiThucHienId);
        nk.setHanhDong(hanhDong);
        nk.setDoiTuong(doiTuong);
        nk.setDoiTuongId(doiTuongId);
        nk.setNoiDung(noiDung.length() > 500 ? noiDung.substring(0, 500) : noiDung);
        nk.setThoiGian(LocalDateTime.now());
        repository.save(nk);
    }
}
