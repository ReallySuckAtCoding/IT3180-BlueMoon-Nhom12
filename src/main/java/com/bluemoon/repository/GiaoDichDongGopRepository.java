package com.bluemoon.repository;

import com.bluemoon.model.GiaoDichDongGop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface GiaoDichDongGopRepository extends JpaRepository<GiaoDichDongGop, Long> {

    long countByDotDongGopId(Long dotDongGopId);

    @Query("select coalesce(sum(g.soTien), 0) from GiaoDichDongGop g where g.dotDongGop.id = :dotId")
    BigDecimal tongTien(@Param("dotId") Long dotId);

    @Query("select count(distinct g.hoDan.id) from GiaoDichDongGop g where g.dotDongGop.id = :dotId")
    long soHoThamGia(@Param("dotId") Long dotId);

    Optional<GiaoDichDongGop> findByMaThaoTac(String maThaoTac);

    /** Tổng hợp theo hộ cho một đợt: [hoDanId, số lần, tổng tiền] (AC-016B). */
    @Query("select g.hoDan.id, count(g), sum(g.soTien) from GiaoDichDongGop g where g.dotDongGop.id = :dotId and g.hoDan.id in :hoIds group by g.hoDan.id")
    List<Object[]> tongTheoHo(@Param("dotId") Long dotId, @Param("hoIds") Collection<Long> hoIds);
}
