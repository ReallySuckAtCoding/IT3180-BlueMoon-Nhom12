package com.bluemoon.repository;

import com.bluemoon.model.GiaoDichDongGop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;

public interface GiaoDichDongGopRepository extends JpaRepository<GiaoDichDongGop, Long> {

    long countByDotDongGopId(Long dotDongGopId);

    @Query("select coalesce(sum(g.soTien), 0) from GiaoDichDongGop g where g.dotDongGop.id = :dotId")
    BigDecimal tongTien(@Param("dotId") Long dotId);

    @Query("select count(distinct g.hoDan.id) from GiaoDichDongGop g where g.dotDongGop.id = :dotId")
    long soHoThamGia(@Param("dotId") Long dotId);
}
