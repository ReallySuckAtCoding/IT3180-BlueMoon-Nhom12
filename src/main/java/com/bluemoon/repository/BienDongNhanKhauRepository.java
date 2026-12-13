package com.bluemoon.repository;

import com.bluemoon.model.BienDongNhanKhau;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BienDongNhanKhauRepository extends JpaRepository<BienDongNhanKhau, Long> {

    List<BienDongNhanKhau> findByNhanKhauIdOrderByNgayHieuLucDescIdDesc(Long nhanKhauId);

    @Query("""
            select b from BienDongNhanKhau b
            where (:nhanKhauId is null or b.nhanKhau.id = :nhanKhauId)
              and (:hoDanId is null or b.hoCu.id = :hoDanId or b.hoMoi.id = :hoDanId)
            """)
    Page<BienDongNhanKhau> timKiem(@Param("nhanKhauId") Long nhanKhauId, @Param("hoDanId") Long hoDanId,
                                   Pageable pageable);
}
