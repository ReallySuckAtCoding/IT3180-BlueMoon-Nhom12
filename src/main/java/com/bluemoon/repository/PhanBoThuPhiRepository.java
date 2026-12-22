package com.bluemoon.repository;

import com.bluemoon.model.PhanBoThuPhi;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

import java.util.List;

public interface PhanBoThuPhiRepository extends JpaRepository<PhanBoThuPhi, Long> {
    List<PhanBoThuPhi> findByGiaoDichIdOrderById(Long giaoDichId);

    /** Sprint 4 (US-018): phân bổ của các giao dịch thuộc kỳ, kèm giao dịch để lọc theo thời điểm chốt T. */
    @Query("select p from PhanBoThuPhi p join fetch p.giaoDich g join fetch g.bangKe b where b.ky = :ky")
    List<PhanBoThuPhi> theoKy(@Param("ky") LocalDate ky);
}
