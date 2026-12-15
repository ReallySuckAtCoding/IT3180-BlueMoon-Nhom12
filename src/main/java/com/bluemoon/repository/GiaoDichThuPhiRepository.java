package com.bluemoon.repository;

import com.bluemoon.model.GiaoDichThuPhi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface GiaoDichThuPhiRepository extends JpaRepository<GiaoDichThuPhi, Long> {
    Optional<GiaoDichThuPhi> findByMaThaoTac(String maThaoTac);

    Optional<GiaoDichThuPhi> findByBangKeId(Long bangKeId);
}
