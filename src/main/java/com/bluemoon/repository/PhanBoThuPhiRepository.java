package com.bluemoon.repository;

import com.bluemoon.model.PhanBoThuPhi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhanBoThuPhiRepository extends JpaRepository<PhanBoThuPhi, Long> {
    List<PhanBoThuPhi> findByGiaoDichIdOrderById(Long giaoDichId);
}
