package com.bluemoon.repository;

import com.bluemoon.model.NhatKyHoatDong;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NhatKyHoatDongRepository extends JpaRepository<NhatKyHoatDong, Long> {

    List<NhatKyHoatDong> findByDoiTuongAndDoiTuongIdOrderByThoiGianDesc(String doiTuong, Long doiTuongId);

    List<NhatKyHoatDong> findTop10ByOrderByThoiGianDesc();
}
