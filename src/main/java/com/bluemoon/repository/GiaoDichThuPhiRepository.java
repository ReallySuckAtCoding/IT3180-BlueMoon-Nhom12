package com.bluemoon.repository;

import com.bluemoon.model.GiaoDichThuPhi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

import java.util.Optional;

public interface GiaoDichThuPhiRepository extends JpaRepository<GiaoDichThuPhi, Long> {
    Optional<GiaoDichThuPhi> findByMaThaoTac(String maThaoTac);

    Optional<GiaoDichThuPhi> findByBangKeId(Long bangKeId);

    /** Sprint 4 (US-017/018): giao dịch thu phí của mọi bảng kê thuộc kỳ. */
    @Query("select g from GiaoDichThuPhi g join fetch g.bangKe b where b.ky = :ky")
    List<GiaoDichThuPhi> theoKy(@Param("ky") LocalDate ky);
}
