package com.bluemoon.repository;

import com.bluemoon.model.LoaiPhi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LoaiPhiRepository extends JpaRepository<LoaiPhi, Long> {
    Optional<LoaiPhi> findByMa(String ma);
}
