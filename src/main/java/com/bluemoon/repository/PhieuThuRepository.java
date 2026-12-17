package com.bluemoon.repository;

import com.bluemoon.model.PhieuThu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PhieuThuRepository extends JpaRepository<PhieuThu, Long> {
    Optional<PhieuThu> findBySoPhieu(String soPhieu);

    Optional<PhieuThu> findByGiaoDichThuPhiId(Long giaoDichThuPhiId);

    Optional<PhieuThu> findByGiaoDichDongGopId(Long giaoDichDongGopId);
}
